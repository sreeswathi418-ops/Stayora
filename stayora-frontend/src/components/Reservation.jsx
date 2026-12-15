import { useLocation, useNavigate } from 'react-router-dom';
import Header from './Header'
import ImageContainer from './ImageContainer'
import './Reservation.css' 
import { useEffect, useState } from 'react';
import ImageCard from './ImageCard';


export default function Reservation(){

    const uId = localStorage.getItem("userId");

    let navigate = useNavigate();

    let [bookingResponses, setBookingResponses] = useState([]);
    let [propertyResponse, setPropertyResponse] = useState([]);

    useEffect(()=>{

        async function getBookingByUserId(){

        await fetch(`http://localhost:8000/bookings/displaybookingsbyuserid/${uId}`,{
            method:"GET",
            headers: {
                "Content-Type": "application/json",
                Authorization: `Bearer ${localStorage.getItem("token")}`
            }
        }).then(response1 => response1.json())
            .then(data1=>setBookingResponses(data1));
    }
    getBookingByUserId();
},[uId]);
    useEffect(()=>{
        bookingResponses?.forEach((ele) => {
            async function call(){
                await fetch(`http://localhost:8000/properties/getpropertybyid/${ele?.propertyId}`,{ 
                    method:"GET",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${localStorage.getItem("token")}`
                    }
                }).then(response2 => response2?.json())
                  .then(data2 => setPropertyResponse((data)=> ({...data,[ele.propertyId]:data2})));
            }
            call();
        })

    },[bookingResponses])

    return <div >
        <Header></Header>
        <div className="reservationCards">
        {bookingResponses && bookingResponses?.map((item)=> {
            return <div className="reservationCard">
                {propertyResponse[item?.propertyId] && (<ImageCard property={[propertyResponse[item?.propertyId]]}></ImageCard>)}
                Reservation Number : {item?.id}
                <br />
                checkIn : {item?.checkIn}
                <br />
                checkOut : {item?.checkOut}
                <br />
                Memebers : {item?.guestsCount}
                <br />
                <button onClick={()=>navigate("/ticket", {state: {booking: item, property: propertyResponse[item?.propertyId]}})}>View more</button>
            </div>
        }) }
        </div>
        
    </div>

}