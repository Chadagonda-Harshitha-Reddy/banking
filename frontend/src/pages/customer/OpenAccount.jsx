import { useState } from "react";
import { useNavigate } from "react-router-dom";
import API from "../../api/api";
 
export default function OpenAccount() {
 
  const navigate = useNavigate();
 
  const customerId =
    localStorage.getItem("customerid");
 
  const [accountType, setAccountType] =
    useState("SAVINGS");
 
  const openAccount = async () => {
 
    try {
 
      const payload = {
 
  accountnumber:
    "SB" + Math.floor(100000 + Math.random() * 900000),
 
  accounttype: accountType,
 
  balance: 0,
 
  status: "ACTIVE",
 
  customerid: parseInt(customerId)
};
 
      const res = await API.post(
        "/accounts",
        payload
      );
 
      localStorage.setItem(
        "accountid",
        res.data.accountid
      );
 
      alert("Account opened successfully");
 
      navigate("/customer");
 
    } catch (err) {
      console.error(err);
      alert("Failed to open account");
    }
  };
 
  return (
    <div style={{ padding: 30 }}>
      <h2>Open Savings Account</h2>
 
      <select
        value={accountType}
        onChange={(e) =>
          setAccountType(e.target.value)
        }
      >
        <option value="SAVINGS">
          Savings
        </option>
 
        <option value="CURRENT">
          Current
        </option>
      </select>
 
      <br /><br />
 
      <button onClick={openAccount}>
        Open Account
      </button>
    </div>
  );
}