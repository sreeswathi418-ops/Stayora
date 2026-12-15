import Header from './Header'
import './Wishlist.css'
import ImageCard from './ImageCard';
import { useEffect, useState } from 'react';
import ImageContainer from './ImageContainer';

export default function Wishlist(){

    let userId = localStorage.getItem("userId");

    let [ids, setIds] = useState([]);

    useEffect(()=>{

        async function getProperties(){

            const response = await fetch(
                `http://localhost:8000/wish/${userId}`,
                {method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${localStorage.getItem("token")}`,
                }
            });

            let data = await response.json();

            let properties =[];

            data?.forEach( item => {

                async function call2(){
                    
                    await fetch(
                    `http://localhost:8000/properties/getpropertybyid/${item?.propertyId}`,
                    {method: "GET",
                    headers: {
                        "Content-Type": "application/json",
                        Authorization: `Bearer ${localStorage.getItem("token")}`,
                    }}).then((response)=>response.json())
                    .then((x)=>{properties.push(x)
                                setIds([...properties])})
                    console.count();
                }
                call2();
            });
            }
            getProperties();
    },[userId]);
    
    return (
    <div className='wishlist'>
        <Header></Header>
        <div className="main">
        <h3>Explore your Favourites  &#x2192;</h3>
        <ImageContainer property={ids} className="imageContainer"></ImageContainer>
        </div>
    </div>
    )

}