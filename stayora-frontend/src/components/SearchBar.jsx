import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import "./SearchBar.css";

export default function SearchBar() {
    const [query, setQuery] = useState("");
    const [results, setResults] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    useEffect(() => {
        const value = query.trim();
        if (!value) {
            setResults([]);
            setError("");
            setLoading(false);
            return undefined;
        }

        const controller = new AbortController();
        setLoading(true);
        setResults([]);
        setError("");
        const timer = setTimeout(async () => {
            try {
                const response = await fetch(`http://localhost:8000/properties/search?query=${encodeURIComponent(value)}`, {
                    signal: controller.signal
                });
                if (!response.ok) throw new Error("Search request failed");
                setResults(await response.json());
            } catch (requestError) {
                if (requestError.name !== "AbortError") {
                    setResults([]);
                    setError("Could not search properties. Please try again.");
                }
            } finally {
                if (!controller.signal.aborted) setLoading(false);
            }
        }, 250);

        return () => {
            clearTimeout(timer);
            controller.abort();
        };
    }, [query]);

    function openProperty(property) {
        navigate("/property", { state: { item: property } });
        setQuery("");
    }

    return (
        <div className="searchBar">
            <form className="searchBarForm" onSubmit={event => event.preventDefault()}>
                <input
                    type="search"
                    value={query}
                    onChange={event => setQuery(event.target.value)}
                    placeholder="Search city, country, address, or property"
                    aria-label="Search properties"
                    aria-expanded={Boolean(query.trim())}
                    aria-controls="searchBarResults"
                />
                <button type="submit" aria-label="Search">
                    <i className="fa-solid fa-magnifying-glass" />
                </button>
            </form>
            {query.trim() && (
                <div className="searchBarResults" id="searchBarResults" role="listbox">
                    {loading && <p className="searchBarMessage">Searching...</p>}
                    {!loading && error && <p className="searchBarMessage">{error}</p>}
                    {!loading && !error && results.length === 0 && <p className="searchBarMessage">No matching properties found.</p>}
                    {!loading && !error && results.map(property => (
                        <button
                            type="button"
                            className="searchBarResult"
                            key={property.propertyId}
                            onClick={() => openProperty(property)}
                            role="option"
                        >
                            {property.imageUrls?.[0] && <img src={property.imageUrls[0]} alt="" />}
                            <span className="searchBarResultText">
                                <strong>{property.propertyName}</strong>
                                <small>{[property.city, property.country].filter(Boolean).join(", ") || property.address}</small>
                            </span>
                        </button>
                    ))}
                </div>
            )}
        </div>
    );
}
