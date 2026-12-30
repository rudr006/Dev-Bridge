import { useState } from "react";
import { Mail, Lock, User } from "lucide-react";
import "./App.css";

const API_URL = "http://localhost:8080";

function App() {
  const [isLogin, setIsLogin] = useState(true);

  const googleLogin = () => {
    window.location.assign(`${API_URL}/oauth2/authorization/google`);
  };

  const githubLogin = () => {
    window.location.assign(`${API_URL}/oauth2/authorization/github`);
  };

  const handleSubmit = async (e) => {
    // Login: let the browser post the form to Spring Security,
    // which then redirects to /hello
    if (isLogin) return;

    // Signup: send JSON to /save
    e.preventDefault();
    const form = e.currentTarget;

    try {
      const res = await fetch(`${API_URL}/save`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          name: form.elements.name.value,
          email: form.elements.username.value,
          password: form.elements.password.value,
        }),
      });

      if (!res.ok) {
        alert("Signup failed. This email may already be registered.");
        return;
      }

      form.reset();
      setIsLogin(true);
      alert("Account created. Please log in.");
    } catch {
      alert("Could not reach the server. Check Spring Boot and CORS.");
    }
  };

  return (
    <div className="page">
      <div className="auth-card">

        <div className="logo">
          <h1>DevBridge</h1>
          <p>Connect. Build. Grow.</p>
        </div>

        <div className="tabs">
          <button
            type="button"
            className={isLogin ? "active" : ""}
            onClick={() => setIsLogin(true)}
          >
            Login
          </button>

          <button
            type="button"
            className={!isLogin ? "active" : ""}
            onClick={() => setIsLogin(false)}
          >
            Sign Up
          </button>
        </div>

        <div className="heading">
          <h2>{isLogin ? "Welcome Back!" : "Create Account"}</h2>
          <p>
            {isLogin
              ? "Login to continue to your account"
              : "Create an account to get started"}
          </p>
        </div>

        <form
          onSubmit={handleSubmit}
          action={`${API_URL}/login`}
          method="post"
        >

          {!isLogin && (
            <div className="input-group">
              <User size={18} />
              <input
                name="name"
                type="text"
                placeholder="Full Name"
                required
              />
            </div>
          )}

          <div className="input-group">
            <Mail size={18} />
            {/* Spring Security expects the name "username" */}
            <input
              name="username"
              type="email"
              placeholder="Email Address"
              required
            />
          </div>

          <div className="input-group">
            <Lock size={18} />
            <input
              name="password"
              type="password"
              placeholder="Password"
              required
            />
          </div>

          {isLogin && (
            <div className="forgot">
              <a href="#">Forgot Password?</a>
            </div>
          )}

          <button type="submit" className="submit-btn">
            {isLogin ? "Login" : "Create Account"}
          </button>

        </form>

        <div className="divider">
          <span>OR CONTINUE WITH</span>
        </div>

        <div className="social-buttons">

          <button type="button" onClick={googleLogin}>
            <Mail size={19} />
            Google
          </button>

          <button type="button" onClick={githubLogin}>
            <span style={{ fontSize: "19px" }}>●</span>
            GitHub
          </button>

        </div>

      </div>
    </div>
  );
}

export default App;