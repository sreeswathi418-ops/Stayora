import { useEffect, useState } from "react"
import "../components/ImageCard.css"
import {useNavigate} from 'react-router-dom'

export default function ImageCard(props) {

    let navigate = useNavigate();
    let [styling,setStyling] = useState([]);

    let uId = localStorage.getItem("userId");

    useEffect(()=> {
        async function displayWishLists(){

            let response = await fetch(`http://localhost:8000/wish/${uId}`,{
                    method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${localStorage.getItem("token")}`,
                        }
                });
            if(!response.ok){
                alert("Display Wishlists failed !");
                return navigate("/login");
            }

            let data = await response.json();

            props?.property?.forEach(element => {

                if(data.some(wish => wish.propertyId == element.propertyId)){
                    setStyling((styling) => [...styling,element?.propertyId])
                }
                
            });
        }
        displayWishLists();
        
    },[uId, props?.property]);

    async function liking(event, item){

        

        event.stopPropagation();
        
        if(!styling?.includes(item?.propertyId)){
            
            await fetch("http://localhost:8000/wish/liked", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${localStorage.getItem("token")}`,
                        },
                    body: JSON.stringify({
                        userId: localStorage.getItem("userId"),
                        propertyId: item?.propertyId
                    }),
                }).then((response)=>{
                    if(response.ok) 
                        setStyling((styling)=> [...styling,item?.propertyId])})
                        .catch(()=>{alert("Login Required!")
                                   return navigate("/login");
                        })

        }
        else{
            await fetch(`http://localhost:8000/wish/liked/${uId}/${item?.propertyId}`, {
                    method: "DELETE",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${localStorage.getItem("token")}`,
                        },
                    body: JSON.stringify({
                        userId: localStorage.getItem("userId"),
                        propertyId: item?.propertyId
                    }),
            }).then(response =>{
                if(response.ok) 
                setStyling(styling => styling?.filter(ele => ele !== item?.propertyId))})
                .catch(()=>{alert("Login Required!")
                                return navigate("/login");
                        });
            
        }
    }


    return (
        <>
            {props.property.map(item => (
                <div className="imageCard" key={item?.propertyId} onClick={() => navigate("/property", {state:{item}})}>
                    <img src={item.imageUrls?.[0]} alt={item?.country} />

                    <i
                        className={styling.includes(item?.propertyId)? "fa-solid fa-heart" :"fa-regular fa-heart"}
                        style={{color: styling.includes(item?.propertyId)? "red" : ""}}
                        onClick={(event) => liking(event,item)}
                    ></i>

                    <div className="details">
                        <p>{item?.propertyName}</p>
                        <div style={{color:"grey", fontSize:"14px"}}>
                            <p style={{fontSize:"14px", color:"grey"}}>{item?.city} &#9733; {item?.averageRating}</p>
                        </div>
                    </div>
                </div>
            ))}
        </>
    )
}
