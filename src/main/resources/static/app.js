const form = document.querySelector("#planner-form");
const message = document.querySelector("#form-message");
const submitButton = form.querySelector("button[type='submit']");
const resultsSection = document.querySelector("#results");
const itineraryElement = document.querySelector("#itinerary");
let mapLoader;

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    message.textContent = "";
    submitButton.disabled = true;
    submitButton.querySelector(".button-label").textContent = "Dreaming up your trip...";

    const formData = new FormData(form);
    const request = Object.fromEntries(formData.entries());
    request.days = Number(request.days);

    try {
        const response = await fetch("/api/plans", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(request)
        });
        const result = await response.json();
        if (!response.ok) throw new Error(result.error || "We couldn't create your itinerary. Please try again.");
        renderPlan(result);
    } catch (error) {
        message.textContent = error.message || "Something went wrong. Please try again.";
    } finally {
        submitButton.disabled = false;
        submitButton.querySelector(".button-label").textContent = "Dream up my trip";
    }
});

document.querySelector("#new-trip").addEventListener("click", () => {
    resultsSection.hidden = true;
    document.querySelector("#planner").scrollIntoView({ behavior: "smooth" });
});

function renderPlan(plan) {
    document.querySelector("#plan-title").textContent = plan.destination;
    document.querySelector("#plan-overview").textContent = plan.overview;
    itineraryElement.replaceChildren(...plan.days.map(renderDay));
    resultsSection.hidden = false;
    resultsSection.scrollIntoView({ behavior: "smooth", block: "start" });
    renderMap(plan);
}

function renderDay(day) {
    const card = document.createElement("article");
    card.className = "day-card";
    const heading = document.createElement("div");
    heading.className = "day-heading";
    const number = document.createElement("span");
    number.className = "day-number";
    number.textContent = `DAY ${String(day.day).padStart(2, "0")}`;
    const title = document.createElement("h3");
    title.textContent = day.title;
    heading.append(number, title);
    card.append(heading);

    for (const activity of day.activities || []) {
        const row = document.createElement("div");
        row.className = "activity";
        const time = document.createElement("span");
        time.className = "activity-time";
        time.textContent = activity.time;
        const details = document.createElement("div");
        const name = document.createElement("h4");
        name.textContent = activity.name;
        const description = document.createElement("p");
        description.textContent = activity.description;
        details.append(name, description);
        if (activity.location) {
            const location = document.createElement("p");
            location.className = "activity-location";
            location.textContent = `⌖ ${activity.location}`;
            details.append(location);
        }
        row.append(time, details);
        card.append(row);
    }
    return card;
}

async function renderMap(plan) {
    const mapElement = document.querySelector("#map");
    mapElement.replaceChildren();
    try {
        const configResponse = await fetch("/api/config");
        const config = await configResponse.json();
        if (!config.googleMapsApiKey) {
            showMapMessage("Add a Google Maps API key to enable the interactive map.");
            return;
        }
        const google = await loadGoogleMaps(config.googleMapsApiKey);
        const locations = plan.days.flatMap(day => (day.activities || [])
            .filter(activity => activity.location)
            .map(activity => ({ ...activity, day: day.day })));
        const map = new google.maps.Map(mapElement, {
            center: { lat: 20, lng: 0 },
            zoom: 2,
            mapTypeControl: false,
            streetViewControl: false,
            fullscreenControl: true
        });
        const bounds = new google.maps.LatLngBounds();
        const geocoder = new google.maps.Geocoder();
        const locationsToShow = locations.slice(0, 12);
        await Promise.all(locationsToShow.map(async (activity, index) => {
            try {
                const result = await geocoder.geocode({ address: `${activity.location}, ${plan.destination}` });
                const position = result.results[0]?.geometry.location;
                if (!position) return;
                bounds.extend(position);
                new google.maps.Marker({
                    map,
                    position,
                    label: String(index + 1),
                    title: `${activity.name} — Day ${activity.day}`
                });
            } catch {
                // Individual locations can fail to geocode; remaining itinerary markers are still useful.
            }
        }));
        if (!bounds.isEmpty()) {
            map.fitBounds(bounds);
            if (locationsToShow.length === 1) map.setZoom(13);
        } else {
            showMapMessage("We couldn't place these stops on the map. Your itinerary is still ready.");
        }
    } catch (error) {
        showMapMessage(error.message || "The map couldn't be loaded. Check your Google Maps API key.");
    }
}

function showMapMessage(text) {
    const placeholder = document.createElement("div");
    placeholder.className = "map-placeholder";
    placeholder.textContent = text;
    document.querySelector("#map").replaceChildren(placeholder);
}

function loadGoogleMaps(apiKey) {
    if (window.google?.maps) return Promise.resolve(window.google);
    if (mapLoader) return mapLoader;

    mapLoader = new Promise((resolve, reject) => {
        const script = document.createElement("script");
        const callbackName = `googleMapsReady${Date.now()}`;
        window[callbackName] = () => {
            delete window[callbackName];
            resolve(window.google);
        };
        script.src = `https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(apiKey)}&callback=${callbackName}`;
        script.async = true;
        script.onerror = () => {
            delete window[callbackName];
            mapLoader = null;
            reject(new Error("The map couldn't be loaded. Check that your Google Maps key is valid."));
        };
        document.head.append(script);
    });
    return mapLoader;
}
