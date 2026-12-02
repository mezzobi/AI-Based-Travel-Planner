# Wayfarer — AI-Based Travel Planner

A Java 17 / Spring Boot travel planner that creates personalized day-by-day itineraries with Google Gemini and plots suggested stops with Google Maps.

## Requirements

- Java 17 or newer
- Maven 3.6+
- A Gemini API key
- A Google Maps JavaScript API key with Maps JavaScript API and Geocoding API enabled

## Run locally

```bash
export GEMINI_API_KEY="your-gemini-api-key"
export GOOGLE_MAPS_API_KEY="your-google-maps-browser-key"
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The Gemini key is only used by the server. The Google Maps key is sent to the browser for map rendering; restrict it to your local and production website referrers in Google Cloud Console.

The map is optional: the planner and itinerary work without `GOOGLE_MAPS_API_KEY`. Gemini itinerary generation requires `GEMINI_API_KEY`. To use another supported Gemini model, set `GEMINI_MODEL` (defaults to `gemini-3.5-flash-lite`).

## API

`POST /api/plans`

```json
{
  "destination": "Kyoto, Japan",
  "days": 3,
  "travelStyle": "Balanced",
  "interests": "temples, food, quiet gardens"
}
```

`days` must be between 1 and 14. The response includes a destination overview, day titles, and timed activities with map-searchable locations. `GET /api/config` supplies the public Google Maps key to the frontend.

## Verify

```bash
mvn test
```
