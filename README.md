# Manual de Utilizare - Sistem Bancar cu Agenți JADE

## Descriere Generală
Acest proiect implementează un sistem bancar distribuit folosind agenți JADE (Java Agent DEvelopment Framework). Sistemul simulează o bancă cu filiale multiple, unde utilizatorii pot deschide conturi, depune și retrage bani de la orice filială.


## Structura Proiectului
```
BankAgentsProject/
├── src/
│   ├── MainContainer.java          # Punctul de intrare, creează agenții
│   ├── agents/
│   │   ├── CentralManagerAgent.java # Gestionează conturi și tranzacții
│   │   ├── BranchAgent.java        # Reprezintă o filială bancară
│   │   ├── UserGUIAgent.java       # Interfață utilizator (consolă)
│   │   ├── UserAgent.java          # Agent demo pentru testare
│   │   └── LLMAssistantAgent.java  # Asistent financiar
│   ├── behaviours/
│   │   ├── CentralManagerBehaviour.java # Logica CentralManager
│   │   ├── AccountOperationBehaviour.java # Operațiuni bancare
│   │   ├── RegisterInDFBehaviour.java # Înregistrare în DF
│   │   └── ShutdownBehaviour.java   # Închidere sistem
│   └── ontology/
│       ├── BankOntology.java       # Ontologie FIPA
│       ├── Account.java            # Clasă Cont
│       └── Transaction.java       # Clasă Tranzacție
├── lib/
│   ├── jade.jar                   # Biblioteca JADE
│   └── commons-codec-1.3.jar      # Dependență
├── test_gui.py                    # GUI Python pentru testare
├── README.md                      # Documentație scurtă
└── MANUAL.md                      # Acest fișier
```

## Agenți și Roluri

### 1. CentralManagerAgent
- **Rol**: Gestionarea centralizată a tuturor conturilor și tranzacțiilor
- **Funcții**:
  - Creare conturi noi
  - Procesare depuneri/retrageri
  - Verificare solduri
  - Persistență datelor (salvare/încărcare din `accounts.dat`)
- **Servicii DF**: `central-bank-service`

### 2. BranchAgent (x3)
- **Rol**: Reprezintă filiale bancare fizice
- **Funcții**:
  - Procesare cereri de creare cont (forward către CentralManager)
  - Identificare filială în tranzacții
- **Servicii DF**: `branch-service` (ex: `branch-BRANCH-001`)

### 3. UserGUIAgent
- **Rol**: Interfață utilizator pentru operațiuni bancare
- **Funcții**:
  - Acceptă comenzi de la tastatură/consolă
  - Trimite cereri către CentralManager
  - Afișează răspunsuri (numere cont, solduri, erori)
- **Servicii DF**: `gui-service`

### 4. UserAgent
- **Rol**: Agent demonstrativ pentru testare automată
- **Funcții**:
  - Creează automat un cont la pornire
  - Simulează utilizator real

### 5. LLMAssistantAgent
- **Rol**: Asistent financiar bazat pe inteligență artificială
- **Funcții**:
  - Răspunde la întrebări despre operațiuni bancare
  - Oferă sfaturi financiare
- **Servicii DF**: `llm-service`

### 6. Sniffer (adăugat automat)
- **Rol**: Monitorizare comunicații între agenți
- **Funcții**: Capturează și afișează mesajele ACL pentru analiză

## Protocol de Comunicare

### Mesaje FIPA-ACL
Toți agenții comunică folosind protocolul FIPA-ACL cu performative REQUEST/INFORM/FAILURE.

#### Format Mesaje:
- **CREATE_ACCOUNT**: `CREATE_ACCOUNT:nume:suma_initiala:id_filiala`
  - Răspuns: `ACCOUNT_CREATED:numar_cont` (INFORM) sau `ERROR:mesaj` (FAILURE)

- **DEPOSIT**: `DEPOSIT:numar_cont:suma:id_filiala`
  - Răspuns: `DEPOSIT_SUCCESS:noul_sold` (INFORM) sau `ERROR:mesaj` (FAILURE)

- **WITHDRAWAL**: `WITHDRAWAL:numar_cont:suma:id_filiala`
  - Răspuns: `WITHDRAWAL_SUCCESS:noul_sold` (INFORM) sau `ERROR:mesaj` (FAILURE)

- **CHECK_BALANCE**: `CHECK_BALANCE:numar_cont`
  - Răspuns: `BALANCE:sold_curent` (INFORM) sau `ERROR:Account not found` (FAILURE)

- **SHUTDOWN**: `SHUTDOWN`
  - Răspuns: Sistemul se oprește

### Directory Facilitator (DF)
- Agenții se înregistrează în DF pentru a fi găsiți de alți agenți
- Căutare servicii: `central-bank-service`, `branch-service`, `gui-service`, `llm-service`

## Instalare și Rulare

### Cerințe Preliminare
- Java JDK 8+ instalat
- Python 3+ cu tkinter (pentru GUI testare)
- VS Code cu extensie Java

### Pași de Instalare
1. Descarcă/clonează proiectul
2. Verifică că `lib/jade.jar` există (biblioteca JADE)
3. Deschide terminal în folderul proiectului

### Compilare
```bash
javac -cp "lib/*;." -d bin src/**/*.java
```

### Rulare Directă (Consolă)
```bash
java -cp "bin;lib/*" MainContainer
```
- Sistemul pornește toți agenții
- UserGUIAgent așteaptă comenzi în consolă:
  ```
  Available commands:
  1. Create Account
  2. Deposit
  3. Withdraw
  4. Check Balance
  5. Shutdown System
  Enter command number:
  ```

### Rulare cu GUI Python (Recomandat)
```bash
python test_gui.py
```
- Pornește automat Java în fundal
- Interfață grafică cu butoane pentru operațiuni
- Output în timp real din Java

## Exemple de Utilizare

### 1. Creare Cont
**Consolă:**
```
Enter command number: 1
Enter full name: Ion Popescu
Enter initial deposit: 1000
Choose branch (1-Central, 2-North, 3-South): 1
Account creation request sent.
Received: ACCOUNT_CREATED:ACC-1704999999999
Your account number: ACC-1704999999999
```

**GUI Python:**
- Apasă "Create Account"
- Introdu nume, sumă, alege filială
- Vezi în output: "Your account number: ACC-..."

### 2. Depunere Bani
**Consolă:**
```
Enter command number: 2
Enter account number: ACC-1704999999999
Enter deposit amount: 500
Deposit request sent.
Received: DEPOSIT_SUCCESS:1500.0
New balance: 1500.0 RON
```

### 3. Retragere Bani
**Consolă:**
```
Enter command number: 3
Enter account number: ACC-1704999999999
Enter withdrawal amount: 200
Withdrawal request sent.
Received: WITHDRAWAL_SUCCESS:1300.0
New balance: 1300.0 RON
```

### 4. Verificare Sold
**Consolă:**
```
Enter command number: 4
Enter account number: ACC-1704999999999
Balance check request sent.
Received: BALANCE:1300.0
Current balance: 1300.0 RON
```

### 5. Închidere Sistem
**Consolă:**
```
Enter command number: 5
Are you sure you want to shutdown the system? (yes/no): yes
Shutdown request sent.
```
Sistemul salvează datele și se oprește.

## Monitorizare cu Sniffer
- Sniffer-ul pornește automat și monitorizează: CentralManager, Branch1-3, LLMAssistant, User, BankGUI
- Pentru capturi de ecran: Rulează sistemul și efectuează operațiuni
- Sniffer afișează conversațiile REQUEST → INFORM/FAILURE între agenți

## Persistență Date
- Conturile și tranzacțiile se salvează automat în `accounts.dat`
- La repornire, datele se încarcă din fișier
- Dacă fișierul nu există, sistemul pornește cu conturi goale

