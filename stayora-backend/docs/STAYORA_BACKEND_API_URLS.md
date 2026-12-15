# Stayora backend boilerplate

Modules: APIGateway, EurekaServer, UserService, PropertyService, BookingService, ReviewService, and WishListService.

The API Gateway listens on port 8000 and routes `/users/**`, `/properties/**`, `/bookings/**`, `/reviews/**`, and `/wish/**` to their registered Eureka services. The frontend should call the gateway at `http://localhost:8000`; service ports remain available for local service-to-service development.

Run mvn test in each module directory. Start EurekaServer first for service discovery.
