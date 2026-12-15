import { useLocation, useNavigate } from "react-router-dom"
import './Property.css'
import Header from "./Header";
import { useEffect, useState } from "react";

function Property() {


  const {state} = useLocation();
  const property=state?.item;
  const currentUser = (() => {
    try {
      return JSON.parse(localStorage.getItem("user") || "null");
    } catch {
      return null;
    }
  })();
  const [reviews,setReviews] = useState([]);
  const [reviewsLoading, setReviewsLoading] = useState(true);
  const [reviewsError, setReviewsError] = useState("");
  let navigate = useNavigate();
  let [suc,setSuc] = useState(false);
  let [bookingResponse,setBookingResponse] = useState({});

  useEffect(() => {
    const propertyId = property?.propertyId;
    if (!propertyId) {
      setReviews([]);
      setReviewsLoading(false);
      return undefined;
    }

    const controller = new AbortController();
    setReviewsLoading(true);
    setReviewsError("");

    fetch(`http://localhost:8000/reviews/getreviewsbypropertyid/${propertyId}`, {
      signal: controller.signal
    })
      .then(async response => {
        if (!response.ok) throw new Error("Reviews could not be loaded");
        return response.json();
      })
      .then(data => setReviews(Array.isArray(data) ? data : []))
      .catch(error => {
        if (error.name !== "AbortError") {
          setReviews([]);
          setReviewsError("Reviews are temporarily unavailable.");
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setReviewsLoading(false);
      });

    return () => controller.abort();
  }, [property?.propertyId]);

  async function handleSubmit(event){

    event.preventDefault();

    const formData = new FormData(event.currentTarget);
    const values = Object.fromEntries(formData.entries());

    
    
    let response = await fetch(`http://localhost:8000/bookings/bookproperty`,{
      method:"POST",
      headers:{
        "Content-Type": "application/json",
        Authorization: `Bearer ${localStorage.getItem("token")}`
      },
      body: JSON.stringify({
        checkIn: values.in,
        checkOut: values.out,
        propertyId: Number(property?.propertyId),
        userId: Number(localStorage.getItem("userId")),
        guestsCount: Number(values.members),
        bookingStatus: true
      })
});
    let data = await response.json();
    setBookingResponse({
              "checkIn": data?.checkIn,
              "checkOut": data?.checkOut,
              "propertyId": data?.propertyId,
              "userId": data?.userId,
              "guestsCount": data?.guestsCount,
              "availabilityReservationId": data?.availabilityReservationId
    });
  
    if(response.ok)
    setSuc(true);
    else{
      navigate("/login");
      alert("Login please!")
    }
  }

  async function navigateReservation(){

    setSuc(()=> suc(false));
    navigate("/reservation", {state: {bookingResponse}});

  }
  


  return (
    <div >
      {suc && <div className="success" onClick={navigateReservation}>
        <p style={{color:"green",textAlign:"center"}}>Booking Success!</p>
        <span style={{color:"rgb(25, 2, 69)"}}>Reservation Number :</span> {bookingResponse?.availabilityReservationId}
        <br /><br /> 
        <span style={{color:"rgb(25, 2, 69)"}}>Property Name:</span> {property?.propertyName}
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Address :</span> {property?.address}
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Members:</span> {bookingResponse.guestsCount}
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Check - in :</span> {bookingResponse?.checkIn}
        <br /><br />
        <span style={{color:"rgb(25, 2, 69)"}}>Check - out :</span> {bookingResponse?.checkOut}
        </div>}
      <Header className="header"></Header>
      
      <div className="property">
        <h3>{property?.propertyName}</h3>
        
        <div className="images">
          
          <img src={property?.imageUrls?.[0]} alt="Not Found" />
          <img src={property?.imageUrls?.[1]} alt="Not Found" />
          <img src={property?.imageUrls?.[2]} alt="Not Found" />
        </div>
        
        <div >
          
        <div className="middle">
          
          <div className="mainPart">
            
                  <p>{property?.city}</p>
                  <p>{property?.guestsAllowed} guests &#x2022; {property?.bedsAllowed} beds &#x2022; {property?.bathrooms} bathrooms</p>
                  <p><b>Address : </b>{property?.address}</p>
                  <p><b>Rating : </b>{property?.averageRating} &#x2605;</p>
                  <br />
                  <h3>What this place offers to you</h3>
                  
                  {property?.additionalFacilities?.map(ele=>(
                      <p style={{lineHeight:"20px"}}><span style={{color:"green"}}>&#10003;</span> &nbsp; {ele}</p>
                  ))
                  } 
                  
          </div>
          
            <div className="bookingSide">
              <form onSubmit={handleSubmit}>
                  <div className="checks">
                    <div className="checkIn">
                    <label htmlFor="in">Check - in : </label>
                    <br />
                    <input type="date" id="in" name="in"/>
                    </div>
                    <div className="checkOut">
                    <label htmlFor="out">Check - out : </label>
                    <br />
                    <input type="date" name="out" id="out" />
                    </div>
                  </div>
                  <div className="members">
                    <label htmlFor="members">Total Count :</label>
                    <br />
                    <select name="members" id="members">
                      <option value="1">1 Guest</option>
                      <option value="2">2 Guests</option>
                      <option value="3">3 Guests</option>
                    </select>
                  </div>
                  <div className="footerBooking">
                    <p>Free Cancellation with in 3 days</p>
                    <button>Reserve</button>
                  </div>

              </form>
            </div> 
            <h3>Reviews {reviews.length > 0 && `(${reviews.length})`}</h3>
          <div className="commentsSection">
                {reviewsLoading && <p className="reviewsMessage">Loading reviews...</p>}
                {!reviewsLoading && reviewsError && <p className="reviewsMessage">{reviewsError}</p>}
                {!reviewsLoading && !reviewsError && reviews.length === 0 && <p className="reviewsMessage">No reviews yet for this property.</p>}
                {!reviewsLoading && !reviewsError && reviews.map((review) => {
                  const reviewerName = review.reviewerName || "Stayora guest";
                  const currentUserIsReviewer = currentUser?.name?.trim().toLowerCase() === reviewerName.trim().toLowerCase();
                  const photoUrl = review.reviewerPhotoUrl || review.profilePhotoUrl || (currentUserIsReviewer ? currentUser?.profilePhotoUrl : "");
                  const initials = reviewerName.split(/\s+/).slice(0, 2).map(part => part[0]).join("").toUpperCase();
                  return <article className="comments" key={review.reviewId}>
                    <div className="reviewHeader">
                      <div className="reviewerIdentity">
                        <span className="reviewerAvatar">
                          {photoUrl ? <img src={photoUrl} alt={`${reviewerName}'s profile`} /> : initials}
                        </span>
                        <p><b>{reviewerName}</b></p>
                      </div>
                      <p className="reviewRating"><b>{review.rating}</b></p>
                    </div>
                    <p>{review.description}</p>
                  </article>;
                })}
            </div>
          </div>
          
          
          
               
      </div>
    </div>
  </div>
  )
}

export default Property
