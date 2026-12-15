import { useLocation } from 'react-router-dom'
import './Ticket.css'

export default function Ticket(){

    let {state} = useLocation();

    const {booking, property} = state?? {};
    let user;
    try {
      user = JSON.parse(localStorage.getItem('user') || 'null');
    } catch {
      user = null;
    }

    if (!booking || !property) {
      return <p>Booking details are unavailable.</p>;
    }

    return (<div>
      <div className="ticket">
        <h3>Stayora <i class="fa-solid fa-anchor" style={{display:"inline"}}></i></h3>
        <span style={{color:"rgb(25, 2, 69)"}}>Reservation Number: {booking?.availabilityReservationId}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Guest Name: {user?.name ?? 'Unavailable'}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Guest Email: {user?.email ?? 'Unavailable'}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Guest Contact: {user?.contact ?? 'Unavailable'}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Property Name: {property?.propertyName}</span> 
        <br /><br /> 
        <span style={{color:"rgb(25, 2, 69)"}}>Address: {property?.address}</span> 
        <br /><br /> 
        <span style={{color:"rgb(25, 2, 69)"}}>Members: {booking.guestsCount}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Check - in : {booking?.checkIn}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Check - out : {booking?.checkOut}</span> 
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Status : { booking && property && <span style={{color:"green"}}>Success</span>} { !booking && !property && <span style={{color:"red"}}>Failure</span>}</span>
        <br /><br />
        <button className="no-print" onClick={()=>window.print()}>PDF <i class="fa-regular fa-file"></i></button>
        </div>
    </div>)

}
