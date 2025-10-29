// 🌾 Agro Equipment Rental Frontend JS
const BASE_URL = "http://localhost:8080/api";

/* ✅ Universal Toast Message */
function showMessage(msg, type = "success") {
  const alert = document.createElement("div");
  alert.className = `alert alert-${type} position-fixed top-0 end-0 m-3`;
  alert.textContent = msg;
  document.body.appendChild(alert);
  setTimeout(() => alert.remove(), 3000);
}

/* === 🧾 Registration === */
if (document.getElementById("registerForm")) {
  document.getElementById("registerForm").addEventListener("submit", async e => {
    e.preventDefault();
    const data = {
      name: document.getElementById("name").value,
      email: document.getElementById("email").value,
      password: document.getElementById("password").value,
      role: document.getElementById("role").value  // FARMER / OWNER
    };

    const res = await fetch(`${BASE_URL}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data)
    });

    if (res.ok) {
      showMessage("Registration successful! Please login.");
      setTimeout(() => window.location.href = "login.html", 1500);
    } else {
      showMessage("Registration failed! Try again.", "danger");
    }
  });
}

/* === 🔐 Login === */
if (document.getElementById("loginForm")) {
  document.getElementById("loginForm").addEventListener("submit", async e => {
    e.preventDefault();
    const data = {
      email: document.getElementById("email").value,
      password: document.getElementById("password").value
    };

    const res = await fetch(`${BASE_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data)
    });

    const result = await res.json();

    if (res.ok) {
      localStorage.setItem("user", JSON.stringify(result));

      // 🔄 Redirect based on role
      if (result.role === "OWNER") {
        window.location.href = "dashboard-owner.html";
      } else if (result.role === "FARMER") {
        window.location.href = "dashboard-farmer.html";
      } else {
        window.location.href = "equipment.html";
      }

      showMessage("Login successful!");
    } else {
      showMessage("Invalid credentials!", "danger");
    }
  });
}

/* === 🚪 Logout === */
function logout() {
  localStorage.removeItem("user");
  showMessage("Logged out successfully!");
  setTimeout(() => window.location.href = "login.html", 1000);
}

/* === 🧭 Auto Redirect If Logged In === */
document.addEventListener("DOMContentLoaded", () => {
  const user = JSON.parse(localStorage.getItem("user"));
  const current = window.location.pathname.split("/").pop();

  // Redirect logged-in users away from login/register
  if (user && (current === "login.html" || current === "register.html" || current === "index.html")) {
    if (user.role === "OWNER") {
      window.location.href = "dashboard-owner.html";
    } else {
      window.location.href = "dashboard-farmer.html";
    }
  }

  // Redirect logged-out users trying to access dashboards
  if (!user && (current.includes("dashboard") || current.includes("booking"))) {
    window.location.href = "login.html";
  }
});

/* === 🚜 Load Equipment List === */
if (document.getElementById("equipmentList")) {
  fetch(`${BASE_URL}/equipment/available`)
    .then(res => res.json())
    .then(data => {
      const container = document.getElementById("equipmentList");
      if (!data.length) {
        container.innerHTML = "<p>No equipment available right now.</p>";
        return;
      }
      container.innerHTML = data.map(eq => `
        <div class="col-md-4">
          <div class="card mb-4 shadow-lg rounded-4 border-0">
            <div class="card-body text-center">
              <h5 class="fw-bold text-success">${eq.name}</h5>
              <p>${eq.description}</p>
              <p><strong>₹${eq.rentalRate}</strong> / day</p>
              <button class="btn btn-green px-4" onclick="bookEquipment(${eq.id})">
                <i class="bi bi-calendar-check"></i> Book Now
              </button>
            </div>
          </div>
        </div>
      `).join("");
    })
    .catch(() => showMessage("Error fetching equipment list.", "danger"));
}

/* === 📅 Book Equipment === */
async function bookEquipment(id) {
  const user = JSON.parse(localStorage.getItem("user"));
  if (!user) {
    showMessage("Please login to book.", "warning");
    return;
  }

  const booking = {
    equipmentId: id,
    userId: user.id,
    startDate: new Date().toISOString().split("T")[0],
    endDate: new Date(Date.now() + 86400000).toISOString().split("T")[0]
  };

  const res = await fetch(`${BASE_URL}/booking`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(booking)
  });

  if (res.ok) showMessage("Booking successful!");
  else showMessage("Booking failed!", "danger");
}

/* === 💬 Feedback === */
if (document.getElementById("feedbackForm")) {
  document.getElementById("feedbackForm").addEventListener("submit", async e => {
    e.preventDefault();
    const feedback = {
      name: document.getElementById("fName").value,
      email: document.getElementById("fEmail").value,
      message: document.getElementById("fMessage").value
    };

    const res = await fetch(`${BASE_URL}/feedback`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(feedback)
    });

    if (res.ok) showMessage("Feedback submitted!");
    else showMessage("Failed to send feedback!", "danger");
  });
}
