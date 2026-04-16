console.log("login.js loaded");

async function login() {

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    try {
        const res = await fetch("/api/users/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });

        if (!res.ok) {
            alert("Invalid credentials");
            return;
        }

        const user = await res.json();

        // ✅ STORE LOGIN STATE
        localStorage.setItem("userId", user.id);
        localStorage.setItem("role", user.role);

        console.log("LOGIN SUCCESS");
        console.log("Saved userId =", user.id);
        console.log("Saved role =", user.role);

        // ✅ ROLE BASED REDIRECT
        if (user.role === "ADMIN") {
            window.location.href = "/admin/admin.html";
        } else {
            window.location.href = "/index.html";
        }

    } catch (e) {
        console.error(e);
        alert("Login failed");
    }
}