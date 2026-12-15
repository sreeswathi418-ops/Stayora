# Stayora frontend

Preserve the existing property detail layout and typography for small data-display changes.
Property.jsx owns the property detail display; ImageCard passes the full API property through router state.
Availability is an integer inventory count from PropertyService. Display an explicit label, preserve zero, and show “Not available” when the field is missing.
This change introduces no visual tokens or new interaction patterns.
