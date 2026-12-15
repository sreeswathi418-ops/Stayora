import { useState } from "react";
import Header from "./Header";
import "./MyProfile.css";

export default function MyProfile() {
    const [profile, setProfile] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem("user") || "null");
        } catch {
            return null;
        }
    });
    const [editing, setEditing] = useState(false);
    const [saving, setSaving] = useState(false);
    const [uploading, setUploading] = useState(false);
    const [message, setMessage] = useState("");

    async function updateProfile(event) {
        event.preventDefault();
        if (!profile?.userId) return;
        const form = new FormData(event.currentTarget);
        setSaving(true);
        setMessage("");
        try {
            const response = await fetch(`http://localhost:8000/users/updateUserById/${profile.userId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${localStorage.getItem("token")}`
                },
                body: JSON.stringify({
                    name: form.get("name"),
                    email: form.get("email"),
                    contact: form.get("contact"),
                    password: form.get("password")
                })
            });
            if (!response.ok) throw new Error("Profile update failed");
            const updatedProfile = await response.json();
            setProfile(updatedProfile);
            localStorage.setItem("user", JSON.stringify(updatedProfile));
            setEditing(false);
            setMessage("Your profile has been updated.");
        } catch {
            setMessage("We couldn't save your changes. Please try again.");
        } finally {
            setSaving(false);
        }
    }

    async function uploadProfilePhoto(event) {
        const image = event.target.files?.[0];
        if (!image || !profile?.userId) return;
        if (!image.type.startsWith("image/") || image.size > 10 * 1024 * 1024) {
            setMessage("Choose an image under 10 MB.");
            event.target.value = "";
            return;
        }
        const payload = new FormData();
        payload.append("image", image);
        setUploading(true);
        setMessage("");
        try {
            const response = await fetch(`http://localhost:8000/users/${profile.userId}/profile-photo`, {
                method: "POST",
                headers: { Authorization: `Bearer ${localStorage.getItem("token")}` },
                body: payload
            });
            if (!response.ok) throw new Error("Photo upload failed");
            const profilePhotoUrl = await response.text();
            const updatedProfile = { ...profile, profilePhotoUrl };
            setProfile(updatedProfile);
            localStorage.setItem("user", JSON.stringify(updatedProfile));
            setMessage("Profile photo updated.");
        } catch {
            setMessage("We couldn't upload your photo. Please try again.");
        } finally {
            setUploading(false);
            event.target.value = "";
        }
    }

    if (!profile) {
        return (
            <div className="profilePage">
                <Header />
                <main className="profilePageMain">
                    <section className="profileNotice">
                        <i className="fa-regular fa-user" />
                        <h1>Your Stayora profile</h1>
                        <p>Sign in to view and update your account details.</p>
                    </section>
                </main>
            </div>
        );
    }

    const initials = (profile.name || "S").trim().split(/\s+/).slice(0, 2).map(part => part[0]).join("").toUpperCase();

    return (
        <div className="profilePage">
            <Header />
            <main className="profilePageMain">
                <div className="profileHeading">
                    <div>
                        <p className="profileEyebrow">YOUR ACCOUNT</p>
                        <h1>Profile</h1>
                        <p className="profileIntro">Manage your personal details and how you appear on Stayora.</p>
                    </div>
                    
                </div>

                {message && <div className="profileMessage" role="status">{message}</div>}

                <section className="profileCard">
                    <div className="profileIdentity">
                        <div className="profileAvatar">
                            {profile.profilePhotoUrl
                                ? <img src={profile.profilePhotoUrl} alt={`${profile.name}'s profile`} />
                                : <span>{initials}</span>}
                        </div>
                        <div className="profileIdentityText">
                            <span className="profileEyebrow">STAYORA MEMBER</span>
                            <h2>{profile.name || "Welcome"}</h2>
                            <p>{profile.email}</p>
                        </div>
                        <label className="profilePhotoButton">
                            <i className="fa-regular fa-image" />
                            {uploading ? "Uploadingâ€¦" : "Upload"}
                            <input type="file" accept="image/*" onChange={uploadProfilePhoto} disabled={uploading} />
                        </label>
                    </div>

                    <div className="profileCardDivider" />

                    {editing ? (
                        <form className="profileForm" onSubmit={updateProfile}>
                            <div className="profileFormHeading">
                                <div>
                                    <span className="profileEyebrow">PERSONAL DETAILS</span>
                                    <h2>Edit your information</h2>
                                </div>
                            </div>
                            <div className="profileFormGrid">
                                <label>
                                    <span>Full name</span>
                                    <input name="name" type="text" defaultValue={profile.name || ""} required />
                                </label>
                                <label>
                                    <span>Email address</span>
                                    <input name="email" type="email" defaultValue={profile.email || ""} required />
                                </label>
                                <label>
                                    <span>Phone number</span>
                                    <input name="contact" type="tel" defaultValue={profile.contact || ""} />
                                </label>
                                <label>
                                    <span>New password <small>(optional)</small></span>
                                    <input name="password" type="password" autoComplete="new-password" placeholder="Leave blank to keep current password" />
                                </label>
                            </div>
                            <div className="profileActions">
                                <button type="button" className="profileButton profileButtonSecondary" onClick={() => setEditing(false)} disabled={saving}>Cancel</button>
                                <button type="submit" className="profileButton profileButtonPrimary" disabled={saving}>
                                    {saving ? "Savingâ€¦" : "Save changes"}
                                </button>
                            </div>
                        </form>
                    ) : (
                        <div className="profileDetails">
                            <div className="profileDetailsHeading">
                                <div>
                                    <span className="profileEyebrow">PERSONAL DETAILS</span>
                                    <h2>Your information</h2>
                                </div>
                                <button type="button" className="profileButton profileButtonSecondary" onClick={() => { setMessage(""); setEditing(true); }}>
                                    <i className="fa-regular fa-pen-to-square" /> Edit
                                </button>
                            </div>
                            <div className="profileDetailsGrid">
                                <div className="profileDetail">
                                    <span className="profileDetailIcon"><i className="fa-regular fa-user" /></span>
                                    <div><small>Full name</small><p>{profile.name || "Not provided"}</p></div>
                                </div>
                                <div className="profileDetail">
                                    <span className="profileDetailIcon"><i className="fa-regular fa-envelope" /></span>
                                    <div><small>Email address</small><p>{profile.email || "Not provided"}</p></div>
                                </div>
                                <div className="profileDetail">
                                    <span className="profileDetailIcon"><i className="fa-solid fa-phone" /></span>
                                    <div><small>Phone number</small><p>{profile.contact || "Not provided"}</p></div>
                                </div>
                                <div className="profileDetail">
                                    <span className="profileDetailIcon"><i className="fa-solid fa-anchor" /></span>
                                    <div><small>Account type</small><p>{profile.role || "Guest"}</p></div>
                                </div>
                            </div>
                        </div>
                    )}
                </section>
                <p className="profileFootnote">Your account details help hosts and Stayora keep your stays running smoothly.</p>
            </main>
        </div>
    );
}
