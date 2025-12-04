document.addEventListener('DOMContentLoaded', ()=>{

  // Open popup
  document.querySelectorAll(".open-btn").forEach(btn=>{
    btn.addEventListener('click', ()=>{
      const target = btn.dataset.target;
      document.getElementById(target).classList.add('active');
    });
  });

  // Close popup
  document.querySelectorAll(".close").forEach(btn=>{
    btn.addEventListener('click', ()=>{
      btn.closest(".popup").classList.remove('active');
    });
  });

  // Student Registration
  document.getElementById("regStudent").addEventListener('click', ()=>{
    const id = document.getElementById("studentID").value.trim();
    const pass = document.getElementById("studentPass").value.trim();
    const group = document.getElementById("studentGroup").value.trim();

    // تحقق من 7 أرقام للـ ID
    if(!/^\d{7}$/.test(id)) { alert("ID يجب أن يكون 7 أرقام"); return; }
    // تحقق من كلمة المرور: ID@natchue.com
    if(pass !== id + "@natchue.com") { alert("كلمة المرور خاطئة"); return; }
    if(!group) { alert("الفرقه مطلوبة"); return; }

    // تخزين البيانات
    let students = JSON.parse(localStorage.getItem("students")||"[]");
    if(!students.some(s=>s.id===id)){
      students.push({id, pass, group});
      localStorage.setItem("students", JSON.stringify(students));
    }

    window.location.href="stu.html"; // مباشرة للصفحة
  });

  // Doctor Choice Buttons
  document.getElementById("createDoctorBtn").addEventListener('click', ()=>{
    document.getElementById("doctorChoicePopup").classList.remove('active');
    document.getElementById("doctorPopup").classList.add('active');
  });
  document.getElementById("loginDoctorBtn").addEventListener('click', ()=>{
    document.getElementById("doctorChoicePopup").classList.remove('active');
    document.getElementById("doctorLoginPopup").classList.add('active');
  });

  // Doctor Registration
  document.getElementById("regDoctor").addEventListener('click', ()=>{
    const name = document.getElementById("docName").value.trim();
    const email = document.getElementById("docEmail").value.trim();
    const pass = document.getElementById("docPass").value.trim();
    if(!name || !email || !pass) return;

    let doctors = JSON.parse(localStorage.getItem("doctors")||"[]");
    if(!doctors.some(d=>d.email===email)){
      doctors.push({name,email,pass,lectures:[]});
      localStorage.setItem("doctors",JSON.stringify(doctors));
    }
    localStorage.setItem("currentDoctor", JSON.stringify({name,email,pass}));
    window.location.href="doc.html"; // مباشرة للصفحة
  });

  // Doctor Login
  document.getElementById("loginDoctor").addEventListener('click', ()=>{
    const email = document.getElementById("loginEmail").value.trim();
    const pass = document.getElementById("loginPass").value.trim();
    if(!email || !pass) return;

    let doctors = JSON.parse(localStorage.getItem("doctors")||"[]");
    const doctor = doctors.find(d=>d.email===email && d.pass===pass);
    if(!doctor) return;

    localStorage.setItem("currentDoctor", JSON.stringify(doctor));
    window.location.href="doc.html"; // مباشرة للصفحة
  });

});
