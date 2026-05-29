const tokenKey = "bms_token";

function getToken() {
    return localStorage.getItem(tokenKey);
}

function setToken(token) {
    localStorage.setItem(tokenKey, token);
}

function clearToken() {
    localStorage.removeItem(tokenKey);
}

function authHeaders(extra = {}) {
    const headers = { ...extra };
    const token = getToken();
    if (token) {
        headers.Authorization = `Bearer ${token}`;
    }
    return headers;
}

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {}),
            ...authHeaders(options.headers || {})
        }
    });
    const body = await response.json();
    if (!response.ok || body.success === false) {
        const message = body.message || body.error || "Request failed";
        throw new Error(typeof message === "string" ? message : JSON.stringify(message));
    }
    return body.data;
}

function setMessage(elementId, message, isError = false) {
    const element = document.getElementById(elementId);
    if (!element) {
        return;
    }
    element.className = `mt-3 small ${isError ? "text-danger" : "text-success"}`;
    element.textContent = message;
}

function formatMoney(amount) {
    return new Intl.NumberFormat("en-IN", { style: "currency", currency: "USD" }).format(amount);
}

function renderAccounts(rows, tbodyId) {
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    tbody.innerHTML = rows.map((account) => `
        <tr>
            <td>${account.accountNumber}</td>
            <td>${account.accountType}</td>
            <td>${formatMoney(account.balance)}</td>
            <td><span class="badge ${account.status === "ACTIVE" ? "badge-bank" : "badge-warm"}">${account.status}</span></td>
        </tr>
    `).join("");
}

function renderTransactions(rows, tbodyId) {
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    tbody.innerHTML = rows.map((transaction) => `
        <tr>
            <td>${new Date(transaction.transactionDate).toLocaleString()}</td>
            <td>${transaction.transactionType}</td>
            <td>${transaction.senderAccountNumber || "-"}</td>
            <td>${transaction.receiverAccountNumber || "-"}</td>
            <td>${formatMoney(transaction.amount)}</td>
            <td>${transaction.status}</td>
        </tr>
    `).join("");
}

function populateAccountSelects(accounts) {
    ["depositAccount", "withdrawAccount", "senderAccount"].forEach((id) => {
        const select = document.getElementById(id);
        if (!select) return;
        select.innerHTML = accounts.map((account) => `<option value="${account.accountNumber}">${account.accountNumber} (${account.accountType})</option>`).join("");
    });
}

async function initLoginPage() {
    const form = document.getElementById("loginForm");
    if (!form) return;
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            const data = await apiRequest("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    email: document.getElementById("loginEmail").value,
                    password: document.getElementById("loginPassword").value
                })
            });
            setToken(data.token);
            setMessage("authMessage", "Login successful. Redirecting...");
            window.location.href = data.role === "ADMIN" ? "/admin.html" : "/dashboard.html";
        } catch (error) {
            setMessage("authMessage", error.message, true);
        }
    });
}

async function initRegisterPage() {
    const form = document.getElementById("registerForm");
    if (!form) return;
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            const data = await apiRequest("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    fullName: document.getElementById("fullName").value,
                    email: document.getElementById("email").value,
                    phone: document.getElementById("phone").value,
                    password: document.getElementById("password").value
                })
            });
            setToken(data.token);
            setMessage("registerMessage", "Registration successful. Redirecting...");
            window.location.href = "/dashboard.html";
        } catch (error) {
            setMessage("registerMessage", error.message, true);
        }
    });
}

async function loadCustomerDashboard() {
    if (!document.getElementById("accountsTable")) return;
    if (!getToken()) {
        window.location.href = "/login.html";
        return;
    }

    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            clearToken();
            window.location.href = "/login.html";
        });
    }

    const refresh = async () => {
        try {
            const profile = await apiRequest("/api/customer/profile");
            document.getElementById("profileName").textContent = profile.fullName;
            document.getElementById("profileMeta").textContent = `${profile.email} | ${profile.phone} | ${profile.role}`;

            const accounts = await apiRequest("/api/account/my-accounts");
            document.getElementById("accountCount").textContent = accounts.length;
            renderAccounts(accounts, "accountsTable");
            populateAccountSelects(accounts);

            if (accounts.length > 0) {
                const accountNo = accounts[0].accountNumber;
                const history = await apiRequest(`/api/transaction/history/${accountNo}`);
                renderTransactions(history, "historyTable");
            }
        } catch (error) {
            setMessage("pageMessage", error.message, true);
        }
    };

    document.getElementById("refreshHistory")?.addEventListener("click", refresh);

    document.getElementById("createAccountForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            await apiRequest("/api/account/create", {
                method: "POST",
                body: JSON.stringify({ accountType: document.getElementById("accountType").value })
            });
            setMessage("pageMessage", "Account created successfully.");
            await refresh();
        } catch (error) {
            setMessage("pageMessage", error.message, true);
        }
    });

    document.getElementById("depositForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            await apiRequest("/api/transaction/deposit", {
                method: "POST",
                body: JSON.stringify({
                    accountNumber: document.getElementById("depositAccount").value,
                    amount: Number(document.getElementById("depositAmount").value),
                    description: document.getElementById("depositDescription").value
                })
            });
            setMessage("pageMessage", "Deposit completed.");
            await refresh();
        } catch (error) {
            setMessage("pageMessage", error.message, true);
        }
    });

    document.getElementById("withdrawForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            await apiRequest("/api/transaction/withdraw", {
                method: "POST",
                body: JSON.stringify({
                    accountNumber: document.getElementById("withdrawAccount").value,
                    amount: Number(document.getElementById("withdrawAmount").value),
                    description: document.getElementById("withdrawDescription").value
                })
            });
            setMessage("pageMessage", "Withdrawal completed.");
            await refresh();
        } catch (error) {
            setMessage("pageMessage", error.message, true);
        }
    });

    document.getElementById("transferForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        try {
            await apiRequest("/api/transaction/transfer", {
                method: "POST",
                body: JSON.stringify({
                    senderAccountNumber: document.getElementById("senderAccount").value,
                    receiverAccountNumber: document.getElementById("receiverAccount").value,
                    amount: Number(document.getElementById("transferAmount").value),
                    description: document.getElementById("transferDescription").value
                })
            });
            setMessage("pageMessage", "Transfer completed.");
            await refresh();
        } catch (error) {
            setMessage("pageMessage", error.message, true);
        }
    });

    await refresh();
}

async function loadAdminPage() {
    if (!document.getElementById("customersTable")) return;
    if (!getToken()) {
        window.location.href = "/login.html";
        return;
    }

    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            clearToken();
            window.location.href = "/login.html";
        });
    }

    const refreshCustomers = async (query = "") => {
        const url = query ? `/api/admin/customers/search?query=${encodeURIComponent(query)}` : "/api/admin/customers";
        const customers = await apiRequest(url);
        const tbody = document.getElementById("customersTable");
        tbody.innerHTML = customers.map((customer) => `
            <tr>
                <td>${customer.fullName}</td>
                <td>${customer.email}</td>
                <td>${customer.role}</td>
            </tr>
        `).join("");
    };

    const refreshAccounts = async () => {
        const accounts = await apiRequest("/api/admin/accounts");
        document.getElementById("adminAccountsTable").innerHTML = accounts.map((account) => `
            <tr>
                <td>${account.accountNumber}</td>
                <td>${account.customerName}</td>
                <td>${account.accountType}</td>
                <td>${formatMoney(account.balance)}</td>
                <td>${account.status}</td>
            </tr>
        `).join("");
    };

    const refreshTransactions = async () => {
        const transactions = await apiRequest("/api/admin/transactions");
        renderTransactions(transactions, "transactionsTable");
    };

    document.getElementById("searchCustomersBtn")?.addEventListener("click", async () => {
        try {
            await refreshCustomers(document.getElementById("customerQuery").value);
        } catch (error) {
            setMessage("adminMessage", error.message, true);
        }
    });

    document.getElementById("refreshAccounts")?.addEventListener("click", async () => {
        try {
            await refreshAccounts();
        } catch (error) {
            setMessage("adminMessage", error.message, true);
        }
    });

    document.getElementById("refreshTransactions")?.addEventListener("click", async () => {
        try {
            await refreshTransactions();
        } catch (error) {
            setMessage("adminMessage", error.message, true);
        }
    });

    document.getElementById("adminAccountForm")?.addEventListener("submit", async (event) => {
        event.preventDefault();
        const accountNo = document.getElementById("adminAccountNo").value;
        const action = event.submitter?.dataset.action || "freeze";
        try {
            await apiRequest(`/api/admin/accounts/${accountNo}/${action}`, { method: "POST" });
            setMessage("adminMessage", `Account ${action}d successfully.`);
            await refreshAccounts();
        } catch (error) {
            setMessage("adminMessage", error.message, true);
        }
    });

    await refreshCustomers();
    await refreshAccounts();
    await refreshTransactions();
}

document.addEventListener("DOMContentLoaded", () => {
    initLoginPage();
    initRegisterPage();
    loadCustomerDashboard();
    loadAdminPage();
});
