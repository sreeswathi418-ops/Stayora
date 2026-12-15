import './App.css';
import Header from './components/Header.jsx';
import ImageContainer from './components/ImageContainer.jsx';
import "@fortawesome/fontawesome-free/css/all.min.css";
import { useEffect, useState } from 'react';
import {BrowserRouter,Routes,Route} from 'react-router-dom';
import Property from './components/Property.jsx';
import MyProfile from './components/MyProfile.jsx';
import Login from './components/Login.jsx';
import SignUp from "./components/SignUp.jsx"
import Reservation from './components/Reservation.jsx';
import Wishlist from './components/Wishlist.jsx';
import Ticket from './components/Ticket.jsx';
import AddProperty from './components/AddProperty.jsx'



function App() {

    let [property1,setProperty1] = useState([]);
    let [property2,setProperty2] = useState([]);
    let [property3,setProperty3] = useState([]);
    let [property4,setProperty4] = useState([]);
    useEffect(()=>{
    fetch("http://localhost:8000/properties/getpropertiesbycountry/UNITED%20STATES")
        .then(res => res.json())
        .then(data => setProperty1(data));
    fetch("http://localhost:8000/properties/getpropertiesbycountry?country=INDIA")
        .then(res => res.json())
        .then(data => setProperty2(data));
    fetch("http://localhost:8000/properties/getpropertiesbycountry?country=ITALY")
        .then(res => res.json())
        .then(data => setProperty3(data));
    
    fetch("http://localhost:8000/properties/getpropertiesbycountry?country=UNITED%20KINGDOM")
        .then(res => res.json())
        .then(data => setProperty4(data));
    }
,[]);
    return (
        <BrowserRouter> 
        <Routes>
        <Route path="/" element={

        <div className='app'>
            
            <Header></Header>
            <br />
            <div className="image">
                <h3>{property1?.[0]?.country} &#x2192;</h3>
                <ImageContainer property={property1}></ImageContainer>
                <h3>{property2?.[0]?.country} &#x2192;</h3>
                <ImageContainer property={property2}></ImageContainer>
                <h3>{property3?.[0]?.country} &#x2192;</h3>
                <ImageContainer property={property3}></ImageContainer>
                <h3>{property4?.[0]?.country} &#x2192;</h3>
                <ImageContainer property={property4}></ImageContainer>
            </div>
            <br /><br />
            <footer>

            </footer>

        </div>
        } />
        <Route path="/Property" element={<Property />} />
        <Route path="/myprofile" element={<MyProfile />} />
        <Route path="/login" element={<Login />}/>
        <Route path="/signup" element={<SignUp />}/>
        <Route path="/reservation" element={<Reservation/>}/>
        <Route path="/wishlist" element={<Wishlist/>}/>
        <Route path="/ticket" element={<Ticket/>}/>
        <Route path="/addproperty" element={<AddProperty/>}/>
        
        </Routes>
        </BrowserRouter>
    );
}

export default App;
