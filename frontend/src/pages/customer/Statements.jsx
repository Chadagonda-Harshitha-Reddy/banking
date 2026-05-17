import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import API from "../../api/api";
import { formatDate } from "../../utils/formatDate";
import "./customer.css";

export default function Statements() {
  const navigate = useNavigate();
  const [transactions, setTransactions] = useState([]);
  const [filtered, setFiltered] = useState([]);
  const [fromDate, setFromDate] = useState("");
  const [toDate, setToDate] = useState("");
  const [accountDetails, setAccountDetails] = useState(null);   // will store tx.account object
  const [customerDetails, setCustomerDetails] = useState(null); // will store tx.account.customer object

  const accountNumber = localStorage.getItem("accountnumber"); // ex: "SB100001"

  const filterTransactionsByAccount = (txs, accNumber) => {
    const acc = String(accNumber || "").toLowerCase();

    return Array.isArray(txs)
      ? txs.filter((tx) => {
          const candidates = [
            String(tx?.account?.accountnumber || "").toLowerCase(),
            String(tx?.accountnumber || "").toLowerCase(),
            String(tx?.account_number || "").toLowerCase(),
            String(tx?.fromnumber || "").toLowerCase(),
            String(tx?.tonumber || "").toLowerCase(),
            String(tx?.from_number || "").toLowerCase(),
            String(tx?.to_number || "").toLowerCase(),
            String(tx?.fromAccount?.accountnumber || "").toLowerCase(),
            String(tx?.toAccount?.accountnumber || "").toLowerCase(),
          ];
          return candidates.some((v) => v === acc);
        })
      : [];
  };

  const getTransactionDate = (tx) =>
    formatDate(
      tx?.txntimestamp ||
        tx?.timestamp ||
        tx?.createdAt ||
        tx?.created_at ||
        tx?.date ||
        tx?.createdat
    );

  const getTransactionAmount = (tx) => {
    if (typeof tx?.amount === "number") return tx.amount;
    if (typeof tx?.amount === "string" && tx.amount.trim() !== "") return Number(tx.amount);

    // fallback if some endpoints send credit/debit
    if (typeof tx?.credit === "number" || typeof tx?.debit === "number") {
      return (tx.credit || 0) - (tx.debit || 0);
    }

    return 0;
  };

  const getTransactionDescription = (tx) =>
    tx?.txntype || tx?.description || tx?.type || tx?.transactionType || "Transaction";

  const getTransactionRef = (tx) => tx?.txnid || tx?.refId || tx?.refid || tx?.id || "";

  // ✅ FETCH STATEMENT using API Gateway "/api/transactions/all"
  const fetchStatement = async () => {
    try {
      const res = await API.get("/api/transactions/all");
      const allTx = Array.isArray(res.data) ? res.data : [];

      const myTx = filterTransactionsByAccount(allTx, accountNumber);

      setTransactions(myTx);
      setFiltered(myTx);

      // ✅ Extract account + customer from your backend shape
      // each tx looks like: { account: { accountnumber, balance, customer: {...} }, ... }
      if (myTx.length > 0) {
        const first = myTx[0];
        if (first?.account) setAccountDetails(first.account);
        if (first?.account?.customer) setCustomerDetails(first.account.customer);
      }
    } catch (err) {
      console.error("Statement Error:", err);
      setTransactions([]);
      setFiltered([]);
    }
  };

  useEffect(() => {
    fetchStatement();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // 🎯 FILTER FUNCTION
  const handleFilter = () => {
    const filteredData = transactions.filter((tx) => {
      const raw =
        tx?.txntimestamp ||
        tx?.timestamp ||
        tx?.createdAt ||
        tx?.created_at ||
        tx?.date ||
        tx?.createdat;

      const txDate = raw ? new Date(raw) : null;

      const from = fromDate ? new Date(fromDate) : null;
      const to = toDate ? new Date(toDate) : null;

      if (!txDate || isNaN(txDate.getTime())) return false;

      const toEnd = to ? new Date(to.setHours(23, 59, 59, 999)) : null;

      return (!from || txDate >= from) && (!toEnd || txDate <= toEnd);
    });

    setFiltered(filteredData);
  };

  // 🎯 PDF DOWNLOAD
  const handleDownloadPDF = () => {
    const doc = new jsPDF();

    let yPosition = 20;
    const lineHeight = 7;
    const margin = 14;

    doc.setFontSize(20);
    doc.text("IG Bank Statement", margin, yPosition);
    yPosition += 12;

    doc.setFontSize(11);

    // ✅ CUSTOMER DETAILS SECTION (includes Account No + Balance as requested)
    doc.text("--- Customer Details ---", margin, yPosition);
    yPosition += lineHeight + 2;

    doc.text(`Name: ${customerDetails?.fullname || "N/A"}`, margin, yPosition);
    yPosition += lineHeight;

    if (customerDetails?.email) {
      doc.text(`Email: ${customerDetails.email}`, margin, yPosition);
      yPosition += lineHeight;
    }

    if (customerDetails?.phone) {
      doc.text(`Phone: ${customerDetails.phone}`, margin, yPosition);
      yPosition += lineHeight;
    }

    if (customerDetails?.address) {
      doc.text(`Address: ${customerDetails.address}`, margin, yPosition);
      yPosition += lineHeight;
    }

    if (customerDetails?.kycstatus) {
      doc.text(`KYC Status: ${customerDetails.kycstatus}`, margin, yPosition);
      yPosition += lineHeight;
    }

    // ✅ Account No + Balance (from tx.account.*)
    doc.text(
      `Account Number: ${accountDetails?.accountnumber || accountNumber || "N/A"}`,
      margin,
      yPosition
    );
    yPosition += lineHeight;

    // IMPORTANT: use ?? so 0 doesn't become N/A
    doc.text(
      `Current Balance: Rs. ${accountDetails?.balance ?? "N/A"}`,
      margin,
      yPosition
    );
    yPosition += lineHeight;

    yPosition += 3;

    // ✅ Period text
    const periodText =
      fromDate && toDate
        ? `Period: ${fromDate} to ${toDate}`
        : fromDate
        ? `Period: ${fromDate} to Today`
        : toDate
        ? `Period: Beginning to ${toDate}`
        : `Period: Beginning to Today`;

    doc.text(periodText, margin, yPosition);
    yPosition += 8;

    // ✅ Transactions Table
    autoTable(doc, {
      startY: yPosition,
      head: [["Date & Time", "Type", "Amount", "Transaction ID"]],
      body: filtered.map((tx) => {
        const txDate = getTransactionDate(tx);
        const amount = getTransactionAmount(tx);

        // ✅ Fix superscript issue: DO NOT use ₹ in jsPDF default font
        const amountStr = `Rs. ${Math.abs(amount).toLocaleString("en-IN")}`;

        return [
          txDate,
          getTransactionDescription(tx),
          amountStr,
          String(getTransactionRef(tx)),
        ];
      }),
      theme: "grid",
      styles: { fontSize: 10 },
      headStyles: { fillColor: [22, 160, 133] },
    });

    doc.save("bank_statement.pdf");
  };

  return (
    <div className="dashboard-container">
      {/* Back Button */}
      <button onClick={() => navigate('/customer-dashboard')} style={{ marginBottom: '20px', padding: '8px 16px', backgroundColor: '#16a085', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '14px' }}>
        ← Back to Dashboard
      </button>

      <h2>Bank Statement</h2>

      {/* 🔥 CUSTOMER DETAILS */}
      {customerDetails && (
        <div className="account-box">
          <p><strong>Name:</strong> {customerDetails.fullname}</p>
          <p><strong>Email:</strong> {customerDetails.email}</p>
          <p><strong>Phone:</strong> {customerDetails.phone}</p>
          <p><strong>Address:</strong> {customerDetails.address}</p>
          <p><strong>KYC Status:</strong> {customerDetails.kycstatus}</p>
        </div>
      )}

      {/* 🔥 ACCOUNT DETAILS (from tx.account) */}
      {(accountDetails || accountNumber) && (
        <div className="account-box">
          <p><strong>Account Number:</strong> {accountDetails?.accountnumber || accountNumber}</p>
          <p><strong>Account Type:</strong> {accountDetails?.accounttype || "N/A"}</p>
          <p><strong>Current Balance:</strong> ₹ {accountDetails?.balance ?? "N/A"}</p>
          <p><strong>Status:</strong> {accountDetails?.status || "N/A"}</p>
        </div>
      )}

      {/* FILTERS */}
      <div style={{ display: "flex", gap: "10px", marginBottom: "20px" }}>
        <input type="date" value={fromDate} onChange={(e) => setFromDate(e.target.value)} />
        <input type="date" value={toDate} onChange={(e) => setToDate(e.target.value)} />
        <button onClick={handleFilter}>Apply</button>
        <button onClick={handleDownloadPDF}>Download PDF</button>
      </div>

      {/* PERIOD DISPLAY */}
      <div style={{ marginBottom: "20px", padding: "10px", backgroundColor: "#f5f5f5", borderRadius: "4px" }}>
        <p><strong>Period:</strong> {fromDate ? fromDate : "Beginning"} to {toDate ? toDate : "Today"}</p>
      </div>

      {/* TRANSACTIONS */}
      <div className="transactions">
        {filtered.length === 0 ? (
          <p>No transactions found</p>
        ) : (
          filtered.map((tx, index) => {
            const txDate = getTransactionDate(tx);
            const amount = getTransactionAmount(tx);

            return (
              <div key={index} className="transaction-item">
                <div>
                  <p>{getTransactionDescription(tx)}</p>
                  <p className="date">{txDate}</p>
                  <p className="ref">Transaction ID: {getTransactionRef(tx)}</p>
                </div>

                <p className={amount >= 0 ? "credit" : "debit"}>
                  ₹ {Math.abs(amount).toLocaleString("en-IN")}
                </p>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
}
