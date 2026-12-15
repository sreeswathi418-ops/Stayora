import "./ImageContainer.css"
import ImageCard from "./ImageCard"


export default function ImageContainer(props){


    return (
        <div className="imageContainer">
            <ImageCard property={props.property} ></ImageCard>
        </div>
    )
}