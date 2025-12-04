document.addEventListener("DOMContentLoaded", () => {

  const form = document.getElementById("doctorForm");
  const message = document.getElementById("message");
  const locationStatus = document.getElementById("locationStatus");
  const popup = document.getElementById("popup");
  const popupCode = document.getElementById("popupCode");
  const closePopup = document.getElementById("closePopup");

  let doctorLocation = null;

  function showMessage(type, text) {
    message.className = type;
    message.textContent = text;
    message.style.display = "block";
  }

  function generateCode() {
    return Math.floor(100000 + Math.random() * 900000);
  }

  function getLocation() {
    locationStatus.textContent = "Requesting location...";
    if (!navigator.geolocation) {
      locationStatus.textContent = "❌ Geolocation not supported";
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        doctorLocation = pos.coords;
        locationStatus.textContent = `Location: ${doctorLocation.latitude.toFixed(6)}, ${doctorLocation.longitude.toFixed(6)}`;
      },
      (err) => {
        locationStatus.textContent = "❌ Could not get location. Allow access & enable GPS.";
        console.error(err);
      },
      { enableHighAccuracy: true, timeout: 10000 }
    );
  }

  // =============================
  // LOGIN POPUP ALWAYS
  // =============================
  function showLoginPopup(callback) {
    const html = `
      <h3>Doctor Login</h3>
      <label>Email</label>
      <input type="email" id="loginEmail" placeholder="Email">
      <label>Password</label>
      <input type="password" id="loginPass" placeholder="Password">
      <div class="actions">
        <button class="btn-primary" id="loginBtn">Login</button>
        <button class="btn-secondary" id="createBtn">Create Account</button>
      </div>
    `;
    const modal = createModal(html);

    modal.querySelector("#loginBtn").onclick = () => {
      const email = modal.querySelector("#loginEmail").value.trim();
      const pass = modal.querySelector("#loginPass").value.trim();
      if (!email || !pass) return alert("Enter Email & Password");

      let doctors = JSON.parse(localStorage.getItem("doctors") || "[]");
      const doctor = doctors.find(d => d.email === email && d.pass === pass);
      if (!doctor) return alert("❌ Email or password incorrect");

      localStorage.setItem("currentDoctor", JSON.stringify(doctor));
      modal.remove();
      if(callback) callback(); // تفعيل كل حاجة بعد تسجيل الدخول
    };

    modal.querySelector("#createBtn").onclick = () => {
      modal.remove();
      window.location.href = "index.html";
    };
  }

  // =============================
  // MODAL MAKER
  // =============================
  function createModal(html) {
    const backdrop = document.createElement("div");
    backdrop.className = "modal-backdrop";
    backdrop.innerHTML = `<div class="modal">${html}</div>`;
    document.body.appendChild(backdrop);
    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop) backdrop.remove();
    });
    return backdrop;
  }

  // =============================
  // FORM SUBMISSION (START LECTURE)
  // =============================
  function initForm() {
    form.addEventListener("submit", (e) => {
      e.preventDefault();
      const lectureName = document.getElementById("lectureName").value.trim();
      const hours = document.getElementById("hours").value || 0;
      const minutes = document.getElementById("minutes").value || 0;

      if (!lectureName) return showMessage("error", "⚠️ Enter lecture name");
      if (!doctorLocation) return showMessage("error", "⚠️ Location not detected yet");

      const code = generateCode();
      document.getElementById("lecturePass").value = code;

      const lectureData = {
        lectureName,
        code,
        duration: { hours, minutes },
        location: {
          lat: doctorLocation.latitude,
          lng: doctorLocation.longitude
        },
        createdAt: new Date().toISOString()
      };

      localStorage.setItem("currentLecture", JSON.stringify(lectureData));
      popupCode.textContent = code;
      popup.classList.remove("hidden");
      showMessage("success", "Lecture Created Successfully ✔️");
    });

    closePopup.addEventListener("click", () => popup.classList.add("hidden"));
  }

  // =============================
  // SEATING MENU LOGIC
  // =============================
  function initSeatingMenu() {
    const seatingBtn = document.getElementById("seatingBtn");
    const seatingMenu = document.getElementById("seatingMenu");

    seatingBtn.addEventListener("click", (e) => {
      e.stopPropagation();
      seatingMenu.classList.toggle("hidden");
    });

    document.addEventListener("click", (e) => {
      if (!seatingMenu.classList.contains("hidden")) {
        if (!seatingMenu.contains(e.target) && e.target !== seatingBtn) seatingMenu.classList.add("hidden");
      }
    });

    // Edit Lecture Duration
    document.getElementById("editDurationBtn").addEventListener("click", () => {
      seatingMenu.classList.add("hidden");
      const data = JSON.parse(localStorage.getItem("currentLecture")) || {duration:{hours:0,minutes:0}};
      const html = `
        <h3>Edit Lecture Duration</h3>
        <div class="row">
          <label>Hours</label>
          <input type="number" id="modalHours" min="0" max="5" value="${data.duration.hours}">
        </div>
        <div class="row">
          <label>Minutes</label>
          <input type="number" id="modalMinutes" min="0" max="59" value="${data.duration.minutes}">
        </div>
        <div class="actions">
          <button class="btn-secondary" id="cancelDur">Cancel</button>
          <button class="btn-primary" id="saveDur">Save</button>
        </div>
      `;
      const modal = createModal(html);
      modal.querySelector("#cancelDur").onclick = () => modal.remove();
      modal.querySelector("#saveDur").onclick = () => {
        const h = Number(modal.querySelector("#modalHours").value);
        const m = Number(modal.querySelector("#modalMinutes").value);
        data.duration = { hours: h, minutes: m };
        localStorage.setItem("currentLecture", JSON.stringify(data));
        modal.remove();
        alert("Lecture duration updated ✔");
      };
    });

    // Toggle Dark Mode
    document.getElementById("toggleDarkBtn").addEventListener("click", () => {
      seatingMenu.classList.add("hidden");
      const html = `
        <h3>Toggle Dark Mode</h3>
        <p>Switch between light and dark mode.</p>
        <div class="actions">
          <button class="btn-secondary" id="cancelDM">Cancel</button>
          <button class="btn-primary" id="applyDM">Apply</button>
        </div>
      `;
      const modal = createModal(html);
      modal.querySelector("#cancelDM").onclick = () => modal.remove();
      modal.querySelector("#applyDM").onclick = () => {
        const root = document.documentElement;
        if (root.classList.contains("dark-mode")) {
          root.classList.remove("dark-mode");
          localStorage.setItem("darkMode", "off");
        } else {
          root.classList.add("dark-mode");
          localStorage.setItem("darkMode", "on");
        }
        modal.remove();
      };
    });

    // Change Password
    document.getElementById("changePassBtn").addEventListener("click", () => {
      seatingMenu.classList.add("hidden");
      const html = `
        <h3>Change Doctor Password</h3>
        <div class="row">
          <label>New Password</label>
          <input type="password" id="newPass">
        </div>
        <div class="actions">
          <button class="btn-secondary" id="cancelP">Cancel</button>
          <button class="btn-primary" id="saveP">Save</button>
        </div>
      `;
      const modal = createModal(html);
      modal.querySelector("#cancelP").onclick = () => modal.remove();
      modal.querySelector("#saveP").onclick = () => {
        const newPass = modal.querySelector("#newPass").value.trim();
        if (!newPass) return alert("Password cannot be empty");
        const currentDoctor = JSON.parse(localStorage.getItem("currentDoctor"));
        currentDoctor.pass = newPass;
        localStorage.setItem("currentDoctor", JSON.stringify(currentDoctor));
        let doctors = JSON.parse(localStorage.getItem("doctors") || "[]");
        doctors = doctors.map(d => d.email === currentDoctor.email ? currentDoctor : d);
        localStorage.setItem("doctors", JSON.stringify(doctors));
        modal.remove();
        alert("Password changed ✔");
      };
    });
  }

  // =============================
  // INIT
  // =============================
  getLocation();
  showLoginPopup(() => {
    initForm();
    initSeatingMenu();
  });

  // Logout
  document.getElementById("logoutBtn").addEventListener("click", () => {
    localStorage.removeItem("currentDoctor");
    window.location.href = "home.html";
  });
});
