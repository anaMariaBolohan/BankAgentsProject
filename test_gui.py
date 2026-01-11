import subprocess
import threading
import tkinter as tk
from tkinter import messagebox, simpledialog
import time

class BankTesterGUI:
    def __init__(self, root):
        self.root = root
        self.root.title("Bank Agents Tester")
        self.root.geometry("600x400")

        self.proc = None
        self.output_text = tk.Text(root, height=15, width=70)
        self.output_text.pack(pady=10)

        # Add label for output area
        tk.Label(root, text="Java Output:").pack()

        # Add account number display
        account_frame = tk.Frame(root)
        account_frame.pack(pady=5)
        tk.Label(account_frame, text="Last Created Account:").grid(row=0, column=0)
        self.account_var = tk.StringVar()
        self.account_entry = tk.Entry(account_frame, textvariable=self.account_var, state='readonly', width=30)
        self.account_entry.grid(row=0, column=1)

        self.scrollbar = tk.Scrollbar(root, command=self.output_text.yview)
        self.scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.output_text.config(yscrollcommand=self.scrollbar.set)

        # Start Java process
        self.start_java_process()

        # GUI Elements
        button_frame = tk.Frame(root)
        button_frame.pack(pady=10)

        tk.Button(button_frame, text="Create Account", command=self.create_account).grid(row=0, column=0, padx=5, pady=5)
        tk.Button(button_frame, text="Deposit", command=self.deposit).grid(row=0, column=1, padx=5, pady=5)
        tk.Button(button_frame, text="Withdraw", command=self.withdraw).grid(row=0, column=2, padx=5, pady=5)
        tk.Button(button_frame, text="Check Balance", command=self.check_balance).grid(row=1, column=0, padx=5, pady=5)
        tk.Button(button_frame, text="Shutdown", command=self.shutdown).grid(row=1, column=1, padx=5, pady=5)
        tk.Button(button_frame, text="Refresh Output", command=self.refresh_output).grid(row=1, column=2, padx=5, pady=5)

        # Start thread to read output
        self.output_thread = threading.Thread(target=self.read_output, daemon=True)
        self.output_thread.start()

    def start_java_process(self):
        try:
            self.proc = subprocess.Popen(
                ['java', '-cp', 'bin;lib/*', 'MainContainer'],
                stdin=subprocess.PIPE,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
                cwd=r'c:\Users\x\Desktop\BankAgentsProject'
            )
            self.output_text.insert(tk.END, "Java process started successfully.\n")
            self.output_text.insert(tk.END, "Waiting for agents to initialize...\n")
        except Exception as e:
            messagebox.showerror("Error", f"Failed to start Java process: {e}")
            self.proc = None

    def send_command(self, command):
        if self.proc and self.proc.poll() is None:
            try:
                self.proc.stdin.write(command + '\n')
                self.proc.stdin.flush()
            except Exception as e:
                self.output_text.insert(tk.END, f"Error sending command: {e}\n")

    def create_account(self):
        name = simpledialog.askstring("Create Account", "Enter full name:")
        if not name:
            return
        amount = simpledialog.askstring("Create Account", "Enter initial deposit:")
        if not amount:
            return
        branch = simpledialog.askinteger("Create Account", "Choose branch (1-Central, 2-North, 3-South):")
        if branch is None or branch not in [1, 2, 3]:
            return

        self.send_command('1')
        time.sleep(0.1)  # Small delay
        self.send_command(name)
        time.sleep(0.1)
        self.send_command(amount)
        time.sleep(0.1)
        self.send_command(str(branch))
        self.output_text.insert(tk.END, "Account creation request sent. Check the 'Java Output' text area below for the account number.\n")
        self.output_text.see(tk.END)

    def deposit(self):
        account = simpledialog.askstring("Deposit", "Enter account number:")
        if not account:
            return
        amount = simpledialog.askstring("Deposit", "Enter deposit amount:")
        if not amount:
            return
        self.send_command('2')
        time.sleep(0.1)
        self.send_command(account)
        time.sleep(0.1)
        self.send_command(amount)

    def withdraw(self):
        account = simpledialog.askstring("Withdraw", "Enter account number:")
        if not account:
            return
        amount = simpledialog.askstring("Withdraw", "Enter withdrawal amount:")
        if not amount:
            return
        self.send_command('3')
        time.sleep(0.1)
        self.send_command(account)
        time.sleep(0.1)
        self.send_command(amount)

    def check_balance(self):
        account = simpledialog.askstring("Check Balance", "Enter account number:")
        if not account:
            return
        self.send_command('4')
        time.sleep(0.1)
        self.send_command(account)

    def shutdown(self):
        confirm = messagebox.askyesno("Shutdown", "Are you sure you want to shutdown the system?")
        if confirm:
            self.send_command('5')
            time.sleep(0.1)
            self.send_command('yes')
            # Wait for process to end
            try:
                self.proc.wait(timeout=5)  # Wait up to 5 seconds
                self.output_text.insert(tk.END, "System shutdown complete.\n")
            except subprocess.TimeoutExpired:
                self.output_text.insert(tk.END, "Shutdown timeout - force closing.\n")
                self.proc.terminate()
            # Close GUI
            self.root.quit()

    def refresh_output(self):
        # This will trigger reading more output
        pass

    def read_output(self):
        if not self.proc:
            return
        while self.proc.poll() is None:
            try:
                line = self.proc.stdout.readline()
                if line:
                    self.output_text.insert(tk.END, line)
                    self.output_text.see(tk.END)
                    self.root.update()  # Force GUI update
                    if "ACCOUNT_CREATED:" in line:
                        parts = line.split(":")
                        if len(parts) >= 3:
                            account_num = parts[2].strip()
                            self.account_var.set(account_num)
                            messagebox.showinfo("Account Created", f"Your account number is: {account_num}")
            except Exception as e:
                break
        # When process ends
        self.output_text.insert(tk.END, "Java process ended.\n")

if __name__ == "__main__":
    root = tk.Tk()
    app = BankTesterGUI(root)
    root.mainloop()