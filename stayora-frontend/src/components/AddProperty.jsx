import { useState } from "react";
import { useNavigate } from "react-router-dom";
import "./AddProperty.css";
import Header from "./Header";

export default function AddProperty() {
    const [facilities, setFacilities] = useState([]);
    const [facility, setFacility] = useState("");
    const [submitting, setSubmitting] = useState(false);
    const [message, setMessage] = useState("");
    const navigate = useNavigate();

    function addFacility(event) {
        event.preventDefault();
        const value = facility.trim();
        if (value && !facilities.includes(value)) setFacilities(current => [...current, value]);
        setFacility("");
    }

    async function submitProperty(event) {
        event.preventDefault();
        const form = event.currentTarget;
        const values = new FormData(form);
        const images = values.getAll("images").filter(file => file instanceof File && file.size > 0);
        if (!images.length) {
            setMessage("Add at least one property photo to continue.");
            return;
        }

        const property = {
            propertyName: values.get("propertyName").trim(),
            address: values.get("address").trim(),
            city: values.get("city").trim(),
            country: values.get("country").trim(),
            description: values.get("description").trim(),
            price: Number(values.get("price")),
            availability: Number(values.get("availability")),
            guestsAllowed: Number(values.get("guestsAllowed")),
            bedsAllowed: Number(values.get("bedsAllowed")),
            bathrooms: Number(values.get("bathrooms")),
            additionalFacilities: facilities
        };
        const payload = new FormData();
        payload.append("property", new Blob([JSON.stringify(property)], { type: "application/json" }));
        images.forEach(image => payload.append("images", image));

        setSubmitting(true);
        setMessage("");
        try {
            const response = await fetch("http://localhost:8000/properties/addProperty", {
                method: "POST",
                headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
                body: payload
            });
            if (!response.ok) {
                const details = await response.text();
                throw new Error(details || "Property could not be added.");
            }
            const savedProperty = await response.json();
            navigate("/property", { state: { item: savedProperty } });
        } catch (error) {
            setMessage(error.message || "We couldn't add your property. Please try again.");
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <div className="addProperty">
            <Header />
            <main className="addPropertyMain">
                <header className="addPropertyHeading">
                    <span className="addPropertyEyebrow">HOST WITH STAYORA</span>
                    <h1>Tell us about your place</h1>
                    <p>Share the details guests need to picture their next stay.</p>
                </header>

                {message && <div className="addPropertyMessage" role="alert">{message}</div>}

                <form className="addPropertyForm" onSubmit={submitProperty}>
                    <section className="addPropertySection">
                        <div className="addPropertySectionHeading">
                            <div><p>Give your place a name and tell guests where to find it.</p></div>
                        </div>
                        <div className="addPropertyGrid">
                            <label className="addPropertyField addPropertyFieldWide">
                                <span>Property name</span>
                                <input name="propertyName"  required />
                            </label>
                            <label className="addPropertyField">
                                <span>Country</span>
                                <input name="country"  required />
                            </label>
                            <label className="addPropertyField">
                                <span>City</span>
                                <input name="city" placeholder="City" required />
                            </label>
                            <label className="addPropertyField addPropertyFieldWide">
                                <span>Street address</span>
                                <input name="address"  required />
                            </label>
                            <label className="addPropertyField addPropertyFieldWide">
                                <span>Description</span>
                                <textarea name="description" rows="4" placeholder="What makes this place special?" required />
                            </label>
                        </div>
                    </section>

                    <section className="addPropertySection">
                        <div className="addPropertySectionHeading">
                            <div><h2>Stay details</h2><p>Help guests understand the space and availability.</p></div>
                        </div>
                        <div className="addPropertyGrid">
                            <label className="addPropertyField">
                                <span>Price per night</span>
                                <div className="addPropertyInputWithSuffix"><input name="price" type="number"  required /></div>
                            </label>
                            <label className="addPropertyField">
                                <span>Available stays</span>
                                <input name="availability" type="number"  required />
                            </label>
                            <label className="addPropertyField">
                                <span>Guests</span>
                                <input name="guestsAllowed" type="number"  required />
                            </label>
                            <label className="addPropertyField">
                                <span>Beds</span>
                                <input name="bedsAllowed" type="number"  required />
                            </label>
                            <label className="addPropertyField">
                                <span>Bathrooms</span>
                                <input name="bathrooms" type="number" required />
                            </label>
                        </div>
                        <div className="addPropertyFacilityBlock">
                            <label className="addPropertyField" htmlFor="facilityInput">
                                <span>What does your place offer?</span>
                            </label>
                            <div className="addPropertyFacilityEntry">
                                <input id="facilityInput" value={facility} onChange={event => setFacility(event.target.value)} onKeyDown={event => { if (event.key === "Enter") addFacility(event); }} />
                                <button className="addPropertyButton" type="button" onClick={addFacility}>Add</button>
                            </div>
                            {facilities.length > 0 && <div className="addPropertyTags">
                                {facilities.map(item => <span className="addPropertyTag" key={item}>{item}<button type="button" aria-label={`Remove ${item}`} onClick={() => setFacilities(current => current.filter(value => value !== item))}>Ã—</button></span>)}
                            </div>}
                        </div>
                    </section>

                    <section className="addPropertySection">
                        <div className="addPropertySectionHeading">
                            <div><h2>Photos</h2><p>Show guests what makes your place worth the trip.</p></div>
                        </div>
                        <label className="addPropertyPhotoDrop">
                            <span className="addPropertyPhotoIcon"><i className="fa-regular fa-images" /></span>
                            <strong>Choose property photos</strong>
                            <small>JPG, PNG, or WEBP Â· up to 10 MB per image</small>
                            <input name="images" type="file" accept="image/*" multiple required />
                        </label>
                    </section>

                    <footer className="addPropertyActions">
                        <button className="addPropertyButton" type="submit" disabled={submitting}>
                            {submitting ? "Publishingâ€¦" : "Submit"}
                            {!submitting && <i className="fa-solid fa-arrow-right" />}
                        </button>
                    </footer>
                </form>
            </main>
        </div>
    );
}
