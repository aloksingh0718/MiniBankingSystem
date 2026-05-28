import java.util.Scanner;

/**
 * ============================================================
 *        MINI BANKING SYSTEM - Core Java Console App
 *        File: Main.java
 *        Language: Java (Core only, no frameworks)
 * ============================================================
 */
public class Main {

    // ─── CONSTANTS ───────────────────────────────────────────
    static final int MAX_ACCOUNTS    = 100;
    static final int MAX_HISTORY     = 10;   // last 10 transactions per account

    // ─── ACCOUNT DATA ARRAYS ─────────────────────────────────
    static int[]     accountNumbers  = new int[MAX_ACCOUNTS];
    static String[]  holderNames     = new String[MAX_ACCOUNTS];
    static int[]     pins            = new int[MAX_ACCOUNTS];
    static double[]  balances        = new double[MAX_ACCOUNTS];
    static int       totalAccounts   = 0;   // live count of accounts

    // ─── TRANSACTION HISTORY (2-D arrays) ────────────────────
    // historyLog[i][j]   -> j-th transaction string for account i
    // historyCount[i]    -> how many transactions account i has (max 10)
    static String[][] historyLog     = new String[MAX_ACCOUNTS][MAX_HISTORY];
    static int[]      historyCount   = new int[MAX_ACCOUNTS];

    static Scanner sc = new Scanner(System.in);

    // ════════════════════════════════════════════════════════
    //                         MAIN
    // ════════════════════════════════════════════════════════
    public static void main(String[] args) {
        printBanner();
        preloadSampleData();   // seed a few accounts so the app isn't empty

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            System.out.println();

            switch (choice) {
                case 1  -> createAccount();
                case 2  -> depositMoney();
                case 3  -> withdrawMoney();
                case 4  -> checkBalance();
                case 5  -> transferMoney();
                case 6  -> showAllAccounts();
                case 7  -> searchMenu();
                case 8  -> deleteAccount();
                case 9  -> showMiniStatement();
                case 10 -> sortAccountsByBalance();
                case 11 -> adminSummary();
                case 0  -> {
                    System.out.println("  Thank you for using Mini Banking System. Goodbye!\n");
                    running = false;
                }
                default -> System.out.println("  [!] Invalid choice. Please try again.\n");
            }
        }
    }

    // ════════════════════════════════════════════════════════
    //   1. CREATE ACCOUNT
    // ════════════════════════════════════════════════════════
    static void createAccount() {
        printSectionHeader("CREATE NEW ACCOUNT");

        if (totalAccounts >= MAX_ACCOUNTS) {
            System.out.println("  [!] Bank is full. Cannot create more accounts.\n");
            return;
        }

        // Account number
        int accNo = readInt("  Enter Account Number (e.g. 1001): ");
        if (findIndex(accNo) != -1) {
            System.out.println("  [!] Account number already exists. Choose a different one.\n");
            return;
        }

        // Name
        System.out.print("  Enter Account Holder Name      : ");
        sc.nextLine();                          // flush leftover newline
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("  [!] Name cannot be empty.\n");
            return;
        }

        // PIN (4-digit)
        int pin = readInt("  Set 4-digit PIN                : ");
        if (pin < 1000 || pin > 9999) {
            System.out.println("  [!] PIN must be exactly 4 digits.\n");
            return;
        }

        // Initial deposit
        double initDeposit = readDouble("  Initial Deposit Amount (≥ 0)   : ₹");
        if (initDeposit < 0) {
            System.out.println("  [!] Initial deposit cannot be negative.\n");
            return;
        }

        // Store in arrays
        int idx = totalAccounts;
        accountNumbers[idx] = accNo;
        holderNames[idx]    = name;
        pins[idx]           = pin;
        balances[idx]       = initDeposit;
        historyCount[idx]   = 0;
        totalAccounts++;

        addHistory(idx, "Account opened with ₹" + formatAmount(initDeposit));

        System.out.println("\n  ✔ Account created successfully!");
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.printf ("  │  Account No : %-18d │%n", accNo);
        System.out.printf ("  │  Name       : %-18s │%n", name);
        System.out.printf ("  │  Balance    : ₹%-17s │%n", formatAmount(initDeposit));
        System.out.println("  └─────────────────────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   2. DEPOSIT MONEY
    // ════════════════════════════════════════════════════════
    static void depositMoney() {
        printSectionHeader("DEPOSIT MONEY");

        int idx = getAccountIndex("  Enter Account Number: ");
        if (idx == -1) return;

        double amount = readDouble("  Enter Deposit Amount : ₹");
        if (amount <= 0) {
            System.out.println("  [!] Deposit amount must be positive.\n");
            return;
        }

        balances[idx] += amount;
        addHistory(idx, "Deposited ₹" + formatAmount(amount));

        System.out.printf("%n  ✔ ₹%s deposited to Account %d. New Balance: ₹%s%n%n",
                formatAmount(amount), accountNumbers[idx], formatAmount(balances[idx]));
    }

    // ════════════════════════════════════════════════════════
    //   3. WITHDRAW MONEY
    // ════════════════════════════════════════════════════════
    static void withdrawMoney() {
        printSectionHeader("WITHDRAW MONEY");

        int idx = getAccountIndex("  Enter Account Number: ");
        if (idx == -1) return;

        if (!verifyPin(idx)) return;

        double amount = readDouble("  Enter Withdrawal Amount: ₹");
        if (amount <= 0) {
            System.out.println("  [!] Amount must be positive.\n");
            return;
        }
        if (amount > balances[idx]) {
            System.out.println("  [!] Insufficient balance. Available: ₹" + formatAmount(balances[idx]) + "\n");
            return;
        }

        balances[idx] -= amount;
        addHistory(idx, "Withdrawn ₹" + formatAmount(amount));

        System.out.printf("%n  ✔ ₹%s withdrawn from Account %d. Remaining Balance: ₹%s%n%n",
                formatAmount(amount), accountNumbers[idx], formatAmount(balances[idx]));
    }

    // ════════════════════════════════════════════════════════
    //   4. CHECK BALANCE
    // ════════════════════════════════════════════════════════
    static void checkBalance() {
        printSectionHeader("CHECK BALANCE");

        int idx = getAccountIndex("  Enter Account Number: ");
        if (idx == -1) return;

        System.out.println("\n  ┌──────────────────────────────────────┐");
        System.out.printf ("  │  Account No  : %-21d │%n", accountNumbers[idx]);
        System.out.printf ("  │  Name        : %-21s │%n", holderNames[idx]);
        System.out.printf ("  │  Balance     : ₹%-20s │%n", formatAmount(balances[idx]));
        System.out.println("  └──────────────────────────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   5. TRANSFER MONEY
    // ════════════════════════════════════════════════════════
    static void transferMoney() {
        printSectionHeader("TRANSFER MONEY");

        int fromIdx = getAccountIndex("  From Account Number: ");
        if (fromIdx == -1) return;

        if (!verifyPin(fromIdx)) return;

        int toAccNo  = readInt("  To   Account Number: ");
        int toIdx    = findIndex(toAccNo);
        if (toIdx == -1) {
            System.out.println("  [!] Destination account not found.\n");
            return;
        }
        if (fromIdx == toIdx) {
            System.out.println("  [!] Cannot transfer to the same account.\n");
            return;
        }

        double amount = readDouble("  Transfer Amount     : ₹");
        if (amount <= 0) {
            System.out.println("  [!] Amount must be positive.\n");
            return;
        }
        if (amount > balances[fromIdx]) {
            System.out.println("  [!] Insufficient balance. Available: ₹" + formatAmount(balances[fromIdx]) + "\n");
            return;
        }

        // Perform transfer
        balances[fromIdx] -= amount;
        balances[toIdx]   += amount;

        addHistory(fromIdx, "Transferred ₹" + formatAmount(amount) + " to Account " + toAccNo);
        addHistory(toIdx,   "Received    ₹" + formatAmount(amount) + " from Account " + accountNumbers[fromIdx]);

        System.out.printf("%n  ✔ ₹%s transferred from Account %d → Account %d%n",
                formatAmount(amount), accountNumbers[fromIdx], toAccNo);
        System.out.printf("     Your Remaining Balance: ₹%s%n%n", formatAmount(balances[fromIdx]));
    }

    // ════════════════════════════════════════════════════════
    //   6. SHOW ALL ACCOUNTS
    // ════════════════════════════════════════════════════════
    static void showAllAccounts() {
        printSectionHeader("ALL ACCOUNTS");

        if (totalAccounts == 0) {
            System.out.println("  No accounts found.\n");
            return;
        }

        System.out.printf("  Total Accounts: %d%n%n", totalAccounts);
        System.out.println("  ┌────────┬────────────────────────┬──────────────────┐");
        System.out.println("  │ Acc No │ Holder Name            │ Balance          │");
        System.out.println("  ├────────┼────────────────────────┼──────────────────┤");

        for (int i = 0; i < totalAccounts; i++) {
            System.out.printf("  │ %-6d │ %-22s │ ₹%-15s │%n",
                    accountNumbers[i],
                    truncate(holderNames[i], 22),
                    formatAmount(balances[i]));
        }
        System.out.println("  └────────┴────────────────────────┴──────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   7. SEARCH MENU
    // ════════════════════════════════════════════════════════
    static void searchMenu() {
        printSectionHeader("SEARCH ACCOUNT");
        System.out.println("  1. Search by Account Number");
        System.out.println("  2. Search by Account Holder Name");
        int ch = readInt("  Choose: ");
        System.out.println();

        if (ch == 1) {
            int accNo = readInt("  Enter Account Number: ");
            int idx   = findIndex(accNo);
            if (idx == -1) System.out.println("  [!] Account not found.\n");
            else           printAccountDetails(idx);
        } else if (ch == 2) {
            System.out.print("  Enter Name (or part of it): ");
            sc.nextLine();
            String query = sc.nextLine().trim().toLowerCase();
            searchByName(query);
        } else {
            System.out.println("  [!] Invalid choice.\n");
        }
    }

    /** Partial-match search across all holder names */
    static void searchByName(String query) {
        boolean found = false;
        System.out.println();
        System.out.println("  ┌────────┬────────────────────────┬──────────────────┐");
        System.out.println("  │ Acc No │ Holder Name            │ Balance          │");
        System.out.println("  ├────────┼────────────────────────┼──────────────────┤");

        for (int i = 0; i < totalAccounts; i++) {
            if (holderNames[i].toLowerCase().contains(query)) {
                System.out.printf("  │ %-6d │ %-22s │ ₹%-15s │%n",
                        accountNumbers[i],
                        truncate(holderNames[i], 22),
                        formatAmount(balances[i]));
                found = true;
            }
        }

        if (!found) {
            System.out.println("  │              No matching accounts found.             │");
        }
        System.out.println("  └────────┴────────────────────────┴──────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   8. DELETE ACCOUNT
    // ════════════════════════════════════════════════════════
    static void deleteAccount() {
        printSectionHeader("DELETE ACCOUNT");

        int idx = getAccountIndex("  Enter Account Number to Delete: ");
        if (idx == -1) return;

        if (!verifyPin(idx)) return;

        System.out.printf("  Are you sure you want to delete Account %d (%s)? (yes/no): ",
                accountNumbers[idx], holderNames[idx]);
        sc.nextLine();
        String confirm = sc.nextLine().trim().toLowerCase();

        if (!confirm.equals("yes")) {
            System.out.println("  Deletion cancelled.\n");
            return;
        }

        int deletedAccNo = accountNumbers[idx];

        // Shift all accounts left to fill the gap (no ArrayList)
        for (int i = idx; i < totalAccounts - 1; i++) {
            accountNumbers[i]  = accountNumbers[i + 1];
            holderNames[i]     = holderNames[i + 1];
            pins[i]            = pins[i + 1];
            balances[i]        = balances[i + 1];
            historyCount[i]    = historyCount[i + 1];
            historyLog[i]      = historyLog[i + 1];
        }
        totalAccounts--;

        System.out.printf("%n  ✔ Account %d deleted successfully.%n%n", deletedAccNo);
    }

    // ════════════════════════════════════════════════════════
    //   9. MINI STATEMENT (last 10 transactions)
    // ════════════════════════════════════════════════════════
    static void showMiniStatement() {
        printSectionHeader("MINI STATEMENT");

        int idx = getAccountIndex("  Enter Account Number: ");
        if (idx == -1) return;

        System.out.printf("%n  Mini Statement for Account %d (%s)%n",
                accountNumbers[idx], holderNames[idx]);
        System.out.println("  ─────────────────────────────────────────");

        if (historyCount[idx] == 0) {
            System.out.println("  No transactions recorded.\n");
            return;
        }

        for (int j = 0; j < historyCount[idx]; j++) {
            System.out.printf("  %2d. %s%n", j + 1, historyLog[idx][j]);
        }
        System.out.printf("%n  Current Balance: ₹%s%n%n", formatAmount(balances[idx]));
    }

    // ════════════════════════════════════════════════════════
    //   10. SORT ACCOUNTS BY BALANCE (Bubble Sort)
    // ════════════════════════════════════════════════════════
    static void sortAccountsByBalance() {
        printSectionHeader("ACCOUNTS SORTED BY BALANCE");

        if (totalAccounts == 0) {
            System.out.println("  No accounts to sort.\n");
            return;
        }

        // Bubble sort on a local index array – keeps original arrays unchanged
        int[] order = new int[totalAccounts];
        for (int i = 0; i < totalAccounts; i++) order[i] = i;

        for (int i = 0; i < totalAccounts - 1; i++) {
            for (int j = 0; j < totalAccounts - i - 1; j++) {
                if (balances[order[j]] < balances[order[j + 1]]) {
                    int tmp    = order[j];
                    order[j]   = order[j + 1];
                    order[j+1] = tmp;
                }
            }
        }

        System.out.println("  (Sorted: Highest Balance First)\n");
        System.out.println("  ┌──────┬────────┬────────────────────────┬──────────────────┐");
        System.out.println("  │ Rank │ Acc No │ Holder Name            │ Balance          │");
        System.out.println("  ├──────┼────────┼────────────────────────┼──────────────────┤");

        for (int r = 0; r < totalAccounts; r++) {
            int i = order[r];
            System.out.printf("  │  %-3d │ %-6d │ %-22s │ ₹%-15s │%n",
                    r + 1,
                    accountNumbers[i],
                    truncate(holderNames[i], 22),
                    formatAmount(balances[i]));
        }
        System.out.println("  └──────┴────────┴────────────────────────┴──────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   11. ADMIN SUMMARY
    // ════════════════════════════════════════════════════════
    static void adminSummary() {
        printSectionHeader("ADMIN SUMMARY");

        double total = 0;
        double highest = -1, lowest = Double.MAX_VALUE;
        int    highIdx = -1, lowIdx = -1;

        for (int i = 0; i < totalAccounts; i++) {
            total += balances[i];
            if (balances[i] > highest)     { highest = balances[i]; highIdx = i; }
            if (balances[i] < lowest)      { lowest  = balances[i]; lowIdx  = i; }
        }

        System.out.println("  ┌────────────────────────────────────────────┐");
        System.out.printf ("  │  Total Accounts      : %-19d │%n", totalAccounts);
        System.out.printf ("  │  Total Bank Balance  : ₹%-18s │%n", formatAmount(total));

        if (totalAccounts > 0) {
            System.out.printf("  │  Highest Balance     : ₹%-18s │%n", formatAmount(highest));
            System.out.printf("  │  → Holder            : %-19s │%n", truncate(holderNames[highIdx], 19));
            System.out.printf("  │  Lowest Balance      : ₹%-18s │%n", formatAmount(lowest));
            System.out.printf("  │  → Holder            : %-19s │%n", truncate(holderNames[lowIdx], 19));
        }
        System.out.println("  └────────────────────────────────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   HELPER: FIND ACCOUNT INDEX BY ACCOUNT NUMBER
    //   Returns -1 if not found (linear search on array)
    // ════════════════════════════════════════════════════════
    static int findIndex(int accNo) {
        for (int i = 0; i < totalAccounts; i++) {
            if (accountNumbers[i] == accNo) return i;
        }
        return -1;
    }

    /** Prompts for account number and returns its array index. */
    static int getAccountIndex(String prompt) {
        int accNo = readInt(prompt);
        int idx   = findIndex(accNo);
        if (idx == -1) {
            System.out.println("  [!] Account " + accNo + " not found.\n");
        }
        return idx;
    }

    // ════════════════════════════════════════════════════════
    //   HELPER: PIN VERIFICATION
    // ════════════════════════════════════════════════════════
    static boolean verifyPin(int idx) {
        int entered = readInt("  Enter PIN for Account " + accountNumbers[idx] + ": ");
        if (entered != pins[idx]) {
            System.out.println("  [!] Incorrect PIN. Access denied.\n");
            return false;
        }
        return true;
    }

    // ════════════════════════════════════════════════════════
    //   HELPER: ADD TRANSACTION HISTORY (circular overwrite)
    //   Keeps only last MAX_HISTORY (10) entries per account
    // ════════════════════════════════════════════════════════
    static void addHistory(int idx, String entry) {
        if (historyCount[idx] < MAX_HISTORY) {
            // Still filling up
            historyLog[idx][historyCount[idx]] = entry;
            historyCount[idx]++;
        } else {
            // Shift left to drop oldest, add new at end
            for (int j = 0; j < MAX_HISTORY - 1; j++) {
                historyLog[idx][j] = historyLog[idx][j + 1];
            }
            historyLog[idx][MAX_HISTORY - 1] = entry;
        }
    }

    // ════════════════════════════════════════════════════════
    //   HELPER: PRINT SINGLE ACCOUNT DETAILS
    // ════════════════════════════════════════════════════════
    static void printAccountDetails(int idx) {
        System.out.println("\n  ┌──────────────────────────────────────┐");
        System.out.printf ("  │  Account No  : %-21d │%n", accountNumbers[idx]);
        System.out.printf ("  │  Name        : %-21s │%n", holderNames[idx]);
        System.out.printf ("  │  Balance     : ₹%-20s │%n", formatAmount(balances[idx]));
        System.out.println("  └──────────────────────────────────────┘\n");
    }

    // ════════════════════════════════════════════════════════
    //   INPUT HELPERS
    // ════════════════════════════════════════════════════════
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid integer.");
            }
        }
    }

    static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a valid number.");
            }
        }
    }

    // ════════════════════════════════════════════════════════
    //   FORMAT & DISPLAY HELPERS
    // ════════════════════════════════════════════════════════
    static String formatAmount(double amount) {
        // Show two decimal places
        return String.format("%.2f", amount);
    }

    static String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 2) + "..";
    }

    static void printSectionHeader(String title) {
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.printf ("  ║  %-40s║%n", title);
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    static void printMenu() {
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║         MINI BANKING SYSTEM MENU         ║");
        System.out.println("  ╠══════════════════════════════════════════╣");
        System.out.println("  ║  1.  Create Account                      ║");
        System.out.println("  ║  2.  Deposit Money                       ║");
        System.out.println("  ║  3.  Withdraw Money                      ║");
        System.out.println("  ║  4.  Check Balance                       ║");
        System.out.println("  ║  5.  Transfer Money                      ║");
        System.out.println("  ║  6.  Show All Accounts                   ║");
        System.out.println("  ║  7.  Search Account                      ║");
        System.out.println("  ║  8.  Delete Account                      ║");
        System.out.println("  ║  9.  Mini Statement (Transaction History) ║");
        System.out.println("  ║  10. Sort Accounts by Balance            ║");
        System.out.println("  ║  11. Admin Summary                       ║");
        System.out.println("  ║  0.  Exit                                ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
    }

    static void printBanner() {
        System.out.println();
        System.out.println("  ██████╗  █████╗ ███╗   ██╗██╗  ██╗");
        System.out.println("  ██╔══██╗██╔══██╗████╗  ██║██║ ██╔╝");
        System.out.println("  ██████╔╝███████║██╔██╗ ██║█████╔╝ ");
        System.out.println("  ██╔══██╗██╔══██║██║╚██╗██║██╔═██╗ ");
        System.out.println("  ██████╔╝██║  ██║██║ ╚████║██║  ██╗");
        System.out.println("  ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═══╝╚═╝  ╚═╝");
        System.out.println("         Mini Banking System v1.0       ");
        System.out.println("         Built with Core Java           ");
        System.out.println();
    }

    // ════════════════════════════════════════════════════════
    //   PRELOAD SAMPLE DATA (so the app has something to demo)
    // ════════════════════════════════════════════════════════
    static void preloadSampleData() {
        // Account 0
        accountNumbers[0] = 1001; holderNames[0] = "Aarav Shah";
        pins[0] = 1234; balances[0] = 15000.00; historyCount[0] = 0;
        addHistory(0, "Account opened with ₹15000.00");
        addHistory(0, "Deposited ₹5000.00");

        // Account 1
        accountNumbers[1] = 1002; holderNames[1] = "Priya Patel";
        pins[1] = 2345; balances[1] = 8500.50; historyCount[1] = 0;
        addHistory(1, "Account opened with ₹8500.50");

        // Account 2
        accountNumbers[2] = 1003; holderNames[2] = "Rohan Mehta";
        pins[2] = 3456; balances[2] = 25000.00; historyCount[2] = 0;
        addHistory(2, "Account opened with ₹25000.00");
        addHistory(2, "Withdrawn ₹2000.00");

        totalAccounts = 3;

        System.out.println("  [i] 3 sample accounts pre-loaded (Acc# 1001, 1002, 1003).");
        System.out.println("      Default PINs → 1234 / 2345 / 3456\n");
    }
}
