import { Link, useNavigate } from "react-router-dom"
import './Login.css'

export default function Login(){

    const navigate = useNavigate();

    async function handleSubmit(event){
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);

        const response = await fetch(
            "http://localhost:8000/users/login",
             {method: "POST",
             headers: {
                "Content-Type": "application/json"
             },
             body: JSON.stringify({
                email: data.get("email"),
                password: data.get("password"),
             }),
    });

    if (!response.ok) {
        alert("Submission failed");
        return;
    }
    const loginResult = await response.json();
    if (!loginResult.token) {
        alert("Login response did not include a token");
        return;
    }
    if (!loginResult.userId) {
        alert("Login response did not include a user ID");
        return;
    }
    localStorage.setItem("token", loginResult.token);
    localStorage.setItem("userId", String(loginResult.userId));
    localStorage.removeItem("user");

    const userResponse = await fetch(
        `http://localhost:8000/users/searchUserById/${loginResult.userId}`,
        {
            method: "POST",
            headers: {
                Authorization: `Bearer ${loginResult.token}`,
            },
        }
    );

    if (!userResponse.ok) {
        localStorage.removeItem("token");
        localStorage.removeItem("userId");
        localStorage.removeItem("user");
        alert("Could not load your user details");
        return;
    }

    const user = await userResponse.json();
    localStorage.setItem("user", JSON.stringify(user));
    return navigate("/")

    }
    return <div className="loginPage">
            <form onSubmit={handleSubmit} className="login">
                <h2 style={{color:"rgb(185, 50, 50)"}}>Stayora&nbsp;
                    <i className="fa-solid fa-anchor"></i>
                </h2>
                <div>
                    <h3>Welcome Back</h3>
                    <p>Please enter the login information</p>
                </div>
                <br />
                <label htmlFor="email">Email Address : </label>
                <input type="text" id="email" name="email"/>
                <br /><br />
                <label htmlFor="passowrd">Password : </label>
                <input type="password" id="password" name="password"/>
                <button>Login</button>
                <br />
                <span>Do not have an account?</span>
                <Link to="/signup">Sign up</Link>
            </form>
            <div className="sideImage">
                <img src="https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800&q=80" alt="Stayora" />

            </div>
            </div>  

}
