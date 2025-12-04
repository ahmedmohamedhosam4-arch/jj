document.addEventListener("DOMContentLoaded", ()=>{
  const loginPopup = document.getElementById("loginPopup");
  const attendancePage = document.getElementById("attendancePage");
  const loginBtn = document.getElementById("loginBtn");
  const createBtn = document.getElementById("createBtn");
  const loginError = document.getElementById("loginError");

  const attendanceForm = document.getElementById("attendanceForm");
  const messagePopup = document.getElementById("messagePopup");
  const messageText = document.getElementById("messageText");
  const closeMsg = document.getElementById("closeMsg");
  const locationStatus = document.getElementById("locationStatus");

  let studentLocation = null;

  // Get geolocation
  function getLocation(){
    if(!navigator.geolocation){
      locationStatus.textContent = "❌ Geolocation not supported";
      return;
    }
    navigator.geolocation.getCurrentPosition(pos=>{
      studentLocation = pos.coords;
      locationStatus.textContent = `Location: ${studentLocation.latitude.toFixed(6)}, ${studentLocation.longitude.toFixed(6)}`;
    }, err=>{
      locationStatus.textContent="❌ Enable GPS & Allow location.";
      console.error(err);
    }, {enableHighAccuracy:true, timeout:10000});
  }

  getLocation();

  // Login
  loginBtn.addEventListener("click", ()=>{
    const id = document.getElementById("studentLoginID").value.trim();
    const pass = document.getElementById("studentLoginPass").value.trim();
    let students = JSON.parse(localStorage.getItem("students")||"[]");
    const student = students.find(s=>s.id===id && s.pass===pass);
    if(!student){
      loginError.textContent="❌ Incorrect ID or Password";
      return;
    }
    loginPopup.classList.add("hidden");
    attendancePage.classList.remove("hidden");

    // تحقق من قفل الفورم بعد تسجيل الطالب
    initForm(student);
  });

  createBtn.addEventListener("click", ()=>{
    window.location.href="index.html";
  });

  // Attendance form submission
  function initForm(student){
    const lecture = JSON.parse(localStorage.getItem("currentLecture"));
    if(!lecture){
      showMessage("No active lecture currently.");
      attendanceForm.style.display = "none";
      return;
    }

    const lectureEnd = new Date(new Date(lecture.createdAt).getTime() + (lecture.duration.hours*60+lecture.duration.minutes)*60000);
    let formLocked = false;

    // تحقق من LocalStorage إذا كان الطالب سجل بالفعل
    const lockKey = `locked_${student.id}_${lecture.code}`;
    if(localStorage.getItem(lockKey)){
      formLocked = true;
      attendanceForm.style.display = "none";
      showMessage("✔ You have already registered. Form is locked until lecture ends.");
    }

    // Check periodically if lecture ended to unlock form
    const interval = setInterval(()=>{
      if(new Date() >= lectureEnd){
        clearInterval(interval);
        formLocked = false;
        localStorage.removeItem(lockKey); // unlock form after lecture ends
        attendanceForm.style.display = "block";
        showMessage("Lecture ended. You can now register.");
      }
    },5000);

    attendanceForm.addEventListener("submit", e=>{
      e.preventDefault();
      if(formLocked){
        showMessage("Form is currently locked.");
        return;
      }

      const name = document.getElementById("stuName").value.trim();
      const stuID = document.getElementById("stuID").value.trim();
      const lectureCode = Number(document.getElementById("lectureCode").value.trim());
      const group = document.getElementById("stuGroup").value.trim();

      // Check code
      if(lecture.code !== lectureCode){
        showMessage("❌ Lecture code incorrect");
        return;
      }

      // Check location (within 150 meters)
      if(studentLocation && lecture.location){
        const distance = getDistanceFromLatLonInMeters(
          studentLocation.latitude, studentLocation.longitude,
          lecture.location.lat, lecture.location.lng
        );
        if(distance>150){
          showMessage("❌ You are too far from lecture location");
          return;
        }
      }

      const now = new Date();
      if(now>lectureEnd){
        showMessage("Lecture ended, registration closed.");
        return;
      }

      // Save attendance
      let attendance = JSON.parse(localStorage.getItem("attendance")||"[]");
      if(!attendance.some(a=>a.stuID===stuID && a.lectureCode===lectureCode)){
        attendance.push({name, stuID, lectureCode, group, time: now.toISOString()});
        localStorage.setItem("attendance", JSON.stringify(attendance));
        showMessage("✔ Attendance submitted successfully");

        // Lock form immediately after registering
        formLocked = true;
        localStorage.setItem(lockKey,"true");
        attendanceForm.style.display = "none";
      }else{
        showMessage("❌ You already registered for this lecture");
      }
    });
  }

  function showMessage(msg){
    messageText.textContent = msg;
    messagePopup.classList.remove("hidden");
  }

  closeMsg.addEventListener("click", ()=>{
    messagePopup.classList.add("hidden");
  });

  // Distance calculation
  function getDistanceFromLatLonInMeters(lat1,lon1,lat2,lon2){
    const R = 6371000; // Radius in meters
    const dLat = (lat2-lat1)*Math.PI/180;
    const dLon = (lon2-lon1)*Math.PI/180;
    const a = Math.sin(dLat/2)*Math.sin(dLat/2)+Math.cos(lat1*Math.PI/180)*Math.cos(lat2*Math.PI/180)*Math.sin(dLon/2)*Math.sin(dLon/2);
    const c = 2*Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    return R*c;
  }
});
