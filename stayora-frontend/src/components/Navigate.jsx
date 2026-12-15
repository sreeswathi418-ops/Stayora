import { useState } from 'react'
import './Navigate.css'
import { useNavigate } from 'react-router-dom';
import "./Reservation.jsx";

function Navigate() {

    const user = JSON.parse(localStorage.getItem("user") || "null");

    let [val,setVal] = useState(true)
    let navigate = useNavigate();
    function onProfile(){
        setVal(!val);

    }
    function onLogout(){
        localStorage.removeItem("token");
        localStorage.removeItem("userId");
        setVal(true);
        navigate("/login", { replace: true });
    }
    
  return (
    <div className="navigateMenu">
      {!val && (
                <div className="dropdown">
                    <div className="myProfile" onClick={()=> localStorage.getItem("token")? navigate("/myprofile"): navigate("login") }>
                        <i class="fa-regular fa-user" style={{color:"rgb(104, 3, 20)"}}></i>
                        <p > My Profile</p>
                    </div>
                    <div onClick={()=> localStorage.getItem("token")? navigate("/reservation"): alert("Please login!")}>
                        <i class="fa-solid fa-book-open" style={{color:"rgb(104, 104, 3)"}} ></i>
                        <p> My Reservations</p>
                    </div>
                    <div onClick={()=> localStorage.getItem("token")? navigate("/wishlist"): alert("Please login!")}>
                        <i class="fa-solid fa-heart" style={{color:"rgb(176, 6, 6)"}}></i>
                        <p> Wishlist</p>
                    </div>
                    {user?.role == "HOST" && <div onClick={()=> localStorage.getItem("token")? navigate("/addproperty"): alert("Please login!")}>
                        <i class="fa-solid fa-house-flood-water-circle-arrow-right" style={{color:"rgb(3, 76, 122)"}}></i>
                        <p> Add Property</p>
                    </div>}
                    <div onClick={onLogout}>
                        <i class="fa-solid fa-arrow-right-from-bracket" style={{color:"red"}}></i>
                        <p style={{color:"red"}}> Logout</p>
                    </div>
                    
                </div>
            )}
        <button className="button" onClick={onProfile} style={{borderRadius:"20px", border:"1px solid rgb(219, 216, 216)", backgroundColor:"rgb(219, 216, 216)"}}>
            <i class="fa-solid fa-bars"></i>
        </button>
    </div>
  )
}

export default Navigate
