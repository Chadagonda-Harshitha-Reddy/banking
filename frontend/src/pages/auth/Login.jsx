import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import API from "../../api/api";
import "./auth.css";
 
export default function Login() {
 
  const navigate = useNavigate();
 
  const [phone, setPhone] = useState("");
  const [pin, setPin] = useState("");
 
  // Prevent logged-in users from revisiting login
  useEffect(() => {
 
    const isLoggedIn =
      localStorage.getItem("isLoggedIn");
 
    if (isLoggedIn === "true") {
 
      const role =
        localStorage.getItem("role");
 
      if (role === "CUSTOMER") {
        navigate("/customer");
      }
 
      else if (role === "EMPLOYEE") {
        navigate("/employee");
      }
    }
 
  }, [navigate]);
 
  // LOGIN FUNCTION
  // const handleLogin = async () => {
 
  //   if (!phone || !pin) {
  //     alert("Please enter email and password");
  //     return;
  //   }
 
  //   try {
 
  //     // AUTH LOGIN
  //     const res = await API.post("/auth/login", {
  //       username: phone,
  //       password: pin,
  //     });
 
  //     const {
  //       token,
  //       userid,
  //       role,
  //       username
  //     } = res.data;
 
  //     // INVALID ROLE
  //     if (!role) {
  //       alert("Unable to detect user role.");
  //       return;
  //     }
 
  //     // STORE SESSION
  //     localStorage.setItem("token", token);
  //     localStorage.setItem("userid", userid);
  //     localStorage.setItem("role", role);
  //     localStorage.setItem("username", username);
  //     localStorage.setItem("isLoggedIn", "true");
 
  //     // CUSTOMER FLOW
  //     if (role === "CUSTOMER") {
 
  //       try {
 
  //         // GET CUSTOMER DETAILS
  //         const customerRes = await API.get(
  //           `/api/customers/by-user/${userid}`
  //         );
 
  //         const customer = customerRes.data;
 
  //         // STORE CUSTOMER ID
  //         localStorage.setItem(
  //           "customerid",
  //           customer.customerid
  //         );
 
  //         // TRY FETCHING ACCOUNTS
  //         try {
 
  //           const accountRes = await API.get(
  //             `/accounts/customer/${customer.customerid}`
  //           );
  //           console.log("Accounts Response:", accountRes.data);
  //           const accounts = accountRes.data;
 
  //           // IF CUSTOMER HAS NO ACCOUNT
  //           if (!accounts || accounts.length === 0) {
 
  //             navigate("/customer/open-account");
 
  //           } else {
 
  //             // STORE ACCOUNT ID
  //             localStorage.setItem(
  //               "accountid",
  //               accounts[0].accountid
  //             );
 
  //             navigate("/customer");
  //           }
 
  //         } catch (accountErr) {
 
  //           console.error(
  //             "Account Fetch Error:",
  //             accountErr
  //           );
 
  //           // TEMPORARY FALLBACK
  //           navigate("/open-account");
  //         }
 
  //       } catch (customerErr) {
 
  //         console.error(
  //           "Customer Fetch Error:",
  //           customerErr
  //         );
 
  //         alert("Unable to load customer profile");
  //       }
  //     }
 
  //     // EMPLOYEE FLOW
  //     else if (role === "EMPLOYEE") {
 
  //       navigate("/employee");
  //     }
 
  //     // INVALID ROLE
  //     else {
 
  //       alert("Unauthorized role");
 
  //       localStorage.clear();
 
  //       navigate("/login");
  //     }
 
  //   } catch (err) {
 
  //     console.error("Login Error:", err);
 
  //     alert(
  //       err.response?.data?.message ||
  //       "Invalid credentials"
  //     );
  //   }
  // };
const handleLogin = async () => {
 
  if (!phone || !pin) {
    alert("Please enter email and password");
    return;
  }
 
  try {
 
    // AUTH LOGIN
    const res = await API.post("/auth/login", {
      username: phone,
      password: pin,
    });
 
    const {
      token,
      userid,
      role,
      username
    } = res.data;
 
    // INVALID ROLE
    if (!role) {
      alert("Unable to detect user role.");
      return;
    }
 
    // CUSTOMER FLOW
    if (role === "CUSTOMER") {
 
      try {
 
        // GET CUSTOMER DETAILS
        const customerRes = await API.get(
          `/api/customers/by-user/${userid}`
        );
 
        const customer = customerRes.data;
        const kycStatus =
          (customer.kycstatus || customer.kycStatus || "PENDING")
            .toString()
            .toUpperCase();
 
        if (!["VERIFIED", "APPROVED"].includes(kycStatus)) {
          const msg =
            kycStatus === "REJECTED"
              ? "Your KYC has been rejected. Please contact support."
              : "Your KYC status is pending. Please wait for approval.";
 
          alert(msg);
          return;
        }
 
        // STORE SESSION AFTER KYC APPROVAL
        localStorage.setItem("token", token);
        localStorage.setItem("userid", userid);
        localStorage.setItem("role", role);
        localStorage.setItem("username", username);
        localStorage.setItem("isLoggedIn", "true");
        localStorage.setItem("name", customer.fullname);
        localStorage.setItem("customerid", customer.customerid);
 
        // FETCH CUSTOMER ACCOUNTS
        const accountRes = await API.get(
          `/accounts/customer/${customer.customerid}`
        );
 
        const accounts = accountRes.data;
 
        console.log("Accounts:", accounts);
 
        // NO ACCOUNT
        if (!accounts || accounts.length === 0) {
          localStorage.removeItem("accountid");
          localStorage.removeItem("accountnumber");
          navigate("/open-account");
          return;
        }
 
        // ACCOUNT EXISTS
        localStorage.setItem("accountid", accounts[0].accountid);
        localStorage.setItem("accountnumber", accounts[0].accountnumber);
        navigate("/customer");
 
      } catch (customerErr) {
        console.error(
          "Customer/Account Fetch Error:",
          customerErr
        );
        alert("Unable to load customer profile");
      }
    }
 
    // EMPLOYEE FLOW
    else if (role === "EMPLOYEE") {
      localStorage.setItem("token", token);
      localStorage.setItem("userid", userid);
      localStorage.setItem("role", role);
      localStorage.setItem("username", username);
      localStorage.setItem("isLoggedIn", "true");
      navigate("/employee");
    }
 
    // INVALID ROLE
    else {
 
      alert("Unauthorized role");
 
      localStorage.clear();
 
      navigate("/login");
    }
 
  } catch (err) {
 
    console.error("Login Error:", err);
 
    alert(
      err.response?.data?.message ||
      "Invalid credentials"
    );
  }
};
  return (
    <div className="login-page">
 
      <div className="login-card">
 
        <h2>Login</h2>
 
        <input
          type="text"
          placeholder="Email"
          value={phone}
          onChange={(e) =>
            setPhone(e.target.value)
          }
        />
 
        <input
          type="password"
          placeholder="Password"
          value={pin}
          onChange={(e) =>
            setPin(e.target.value)
          }
        />
 
        <button onClick={handleLogin}>
          Login
        </button>
 
        <p className="register-link">
 
          New user?{" "}
 
          <span
            onClick={() =>
              navigate("/register")
            }
          >
            Register here
          </span>
 
        </p>
 
      </div>
 
    </div>
  );
}