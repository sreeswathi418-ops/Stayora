import './Header.css'
import SearchBar from './SearchBar'
import Navigate from './Navigate'



export default function Header(){

    return(
        <div className="header">
            
            <h1>Stayora
                <i class="fa-solid fa-anchor" style={{display:"inline"}}></i>
            </h1>
            <SearchBar />
            <Navigate></Navigate>

        </div>
    )

}
