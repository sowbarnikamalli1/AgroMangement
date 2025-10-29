// 🌾 Agro Equipment Rental Frontend JS
const BASE_URL = "http://localhost:8080/api";


function showMessage(msg, type = "success") {
  const alert = document.createElement("div");
  alert.className = `alert alert-${type} position-fixed top-0 end-0 m-3 shadow`;
  alert.textContent = msg;
  document.body.appendChild(alert);
  setTimeout(() => alert.remove(), 3000);
}

/* === 🧾 Registration === */
if (document.getElementById("registerForm")) {
  document.getElementById("registerForm").addEventListener("submit", async e => {
    e.preventDefault();

    const data = {
      name: document.getElementById("regName").value,
      email: document.getElementById("regEmail").value,
      password: document.getElementById("regPassword").value,
      role: document.getElementById("regRole").value // FARMER / OWNER
    };

    try {
      const res = await fetch(`${BASE_URL}/users/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });

      if (res.ok) {
        showMessage(" Registration successful! Redirecting...", "success");
        setTimeout(() => (window.location.href = "booking.html"), 1500);
      } else {
        showMessage(" Registration failed. Try again.", "danger");
      }
    } catch (err) {
      console.error(err);
      showMessage(" Server error. Try again later.", "danger");
    }
  });
}

/* === 🔐 Login === */
if (document.getElementById("loginForm")) {
  document.getElementById("loginForm").addEventListener("submit", async e => {
    e.preventDefault();

    const data = {
      email: document.getElementById("loginEmail").value,
      password: document.getElementById("loginPassword").value
    };

    try {
      const res = await fetch(`${BASE_URL}/users/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      });

      const result = await res.json();

      if (res.ok) {
        localStorage.setItem("user", JSON.stringify(result));
        showMessage(" Login successful!", "success");

        // Redirect based on role
        setTimeout(() => {
          if (result.role === "OWNER") {
            window.location.href = "dashboard-owner.html";
          } else if (result.role === "FARMER") {
            window.location.href = "dashboard-farmer.html";
          } else {
            window.location.href = "equipment.html";
          }
        }, 1200);
      } else {
        showMessage(" Invalid credentials!", "danger");
      }
    } catch (err) {
      console.error(err);
      showMessage(" Server error. Please try again later.", "danger");
    }
  });
}

/* === 🚪 Logout === */
function logout() {
  localStorage.removeItem("user");
  showMessage(" Logged out successfully!", "success");
  setTimeout(() => (window.location.href = "login.html"), 1000);
}

/* === 🧭 Auto Redirect If Logged In === */
document.addEventListener("DOMContentLoaded", () => {
  const user = JSON.parse(localStorage.getItem("user"));
  const current = window.location.pathname.split("/").pop();

  if (user && ["login.html", "register.html", "index.html"].includes(current)) {
    if (user.role === "OWNER") window.location.href = "dashboard-owner.html";
    else window.location.href = "dashboard-farmer.html";
  }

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
      container.innerHTML = data
        .map(
          eq => `
          <div class="col-md-4">
            <div class="card mb-4 shadow-sm border-0 rounded-4">
              <div class="card-body text-center">
                <h5 class="fw-bold text-success">${eq.name}</h5>
                <p>${eq.description}</p>
                <p><strong>₹${eq.rentalRate}</strong> / day</p>
                <button class="btn btn-outline-success px-4" onclick="bookEquipment(${eq.id})">
                  Book Now
                </button>
              </div>
            </div>
          </div>`
        )
        .join("");
    })
    .catch(() => showMessage(" Error fetching equipment list.", "danger"));
}

/* === 📅 Book Equipment === */
async function bookEquipment(id) {
  const user = JSON.parse(localStorage.getItem("user"));
  if (!user) {
    showMessage("Please login to book equipment.", "warning");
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

  if (res.ok) showMessage(" Booking successful!", "success");
  else showMessage(" Booking failed!", "danger");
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

    if (res.ok) showMessage("Feedback submitted!", "success");
    else showMessage(" Failed to send feedback!", "danger");
  });
}
