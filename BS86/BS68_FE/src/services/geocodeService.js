import axios from 'axios';

// Reverse geocode: lat/lng -> address text
export async function reverseGeocodeNominatim(lat, lng) {
    const url = 'https://nominatim.openstreetmap.org/reverse';
    const { data } = await axios.get(url, {
        params: {
            format: 'jsonv2',
            lat,
            lon: lng
        },
        headers: {
            // Nominatim nên có User-Agent
            'Accept-Language': 'vi'
        }
    });

    return data?.display_name || '';
}
