package ontology;

import jade.content.*;
import jade.content.onto.*;
import jade.content.schema.*;

public class BankOntology extends Ontology {

    public static final String ONTOLOGY_NAME = "Bank-Ontology";

    // Concepts
    public static final String ACCOUNT = "Account";
    public static final String TRANSACTION = "Transaction";

    // Predicates
    public static final String HAS_ACCOUNT = "has_account";
    public static final String HAS_TRANSACTION = "has_transaction";

    // Actions
    public static final String CREATE_ACCOUNT = "create_account";
    public static final String DEPOSIT = "deposit";
    public static final String WITHDRAW = "withdraw";
    public static final String CHECK_BALANCE = "check_balance";

    private static Ontology instance = new BankOntology();

    public static Ontology getInstance() {
        return instance;
    }

    private BankOntology() {
        super(ONTOLOGY_NAME, BasicOntology.getInstance());

        try {
            // Account concept
            ConceptSchema accountSchema = new ConceptSchema(ACCOUNT);
            accountSchema.add(ACCOUNT, (PrimitiveSchema) getSchema(BasicOntology.STRING));
            accountSchema.add("accountNumber", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            accountSchema.add("balance", (PrimitiveSchema) getSchema(BasicOntology.FLOAT));
            accountSchema.add("ownerName", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            accountSchema.add("branchId", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            add(accountSchema, Account.class);

            // Transaction concept
            ConceptSchema transactionSchema = new ConceptSchema(TRANSACTION);
            transactionSchema.add("transactionId", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            transactionSchema.add("accountNumber", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            transactionSchema.add("amount", (PrimitiveSchema) getSchema(BasicOntology.FLOAT));
            transactionSchema.add("type", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            transactionSchema.add("branchId", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            transactionSchema.add("timestamp", (PrimitiveSchema) getSchema(BasicOntology.DATE));
            add(transactionSchema, Transaction.class);

            // Predicates
            PredicateSchema hasAccountSchema = new PredicateSchema(HAS_ACCOUNT);
            hasAccountSchema.add("account", (ConceptSchema) getSchema(ACCOUNT));
            add(hasAccountSchema);

            // Actions
            AgentActionSchema createAccountSchema = new AgentActionSchema(CREATE_ACCOUNT);
            createAccountSchema.add("ownerName", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            createAccountSchema.add("initialDeposit", (PrimitiveSchema) getSchema(BasicOntology.FLOAT));
            add(createAccountSchema);

            AgentActionSchema depositSchema = new AgentActionSchema(DEPOSIT);
            depositSchema.add("accountNumber", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            depositSchema.add("amount", (PrimitiveSchema) getSchema(BasicOntology.FLOAT));
            add(depositSchema);

            AgentActionSchema withdrawSchema = new AgentActionSchema(WITHDRAW);
            withdrawSchema.add("accountNumber", (PrimitiveSchema) getSchema(BasicOntology.STRING));
            withdrawSchema.add("amount", (PrimitiveSchema) getSchema(BasicOntology.FLOAT));
            add(withdrawSchema);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
