import './SignUp.css';

export default function SignUp(){

    async function handleSubmit(event){
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);
        
        const response = await fetch(
            "http://localhost:8000/users/addUser",
             {method: "POST",
             headers: {
                "Content-Type": "application/json"
             },
             body: JSON.stringify({
                name: data.get("name"),
                email: data.get("email"),
                contact: data.get("contact"),
                password: data.get("password"),
                role: data.get("role")
             }),
    });
        if (!response.ok){
            return alert("Not Success!");
        }
        return alert("Success!");
    }

    return <div className='signup'>
        <form onSubmit={handleSubmit}>
            <h2>Stayora&nbsp;
                    <i class="fa-solid fa-anchor"></i>
            </h2>
            <div>
                <h3>Welcome</h3>
                <p>Please enter your details to continue</p>
            </div>
            <br />
            <label htmlFor="name">Name :</label>
            <input type="text" id="name" name="name"/>
            <br />
            <label htmlFor="email">Email Address :</label>
            <input type="text" id="email" name="email"/>
            <br />
            <label htmlFor="contact">Contact :</label>
            <input type="number" id="contact" name="contact"/>
            <br />
            <label htmlFor="password">Password :</label>
            <input type="text" id="password" name="password"/>
            <br />
            <label htmlFor="role">Role :</label>
            <select id="role" name="role">
                <option value="HOST">HOST</option>
                <option value="USER">USER</option>
            </select>
            <br />
            <button>Sign in</button>
            
        </form>
        <img src="https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=800&q=80" alt="" />
    </div>
}