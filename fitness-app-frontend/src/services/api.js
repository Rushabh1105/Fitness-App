import axios from "axios"


const API_URL = "http://localhost:8085"


const api = axios.create({
    baseURL: API_URL,
})

api.interceptors.request.use((config) => {
    const userId = localStorage.getItem("userId")
    const token = localStorage.getItem("token")

    if (userId) {
        config.headers["X-User-ID"] = userId
    }

    if (token) {
        config.headers["Authorization"] = `Bearer ${token}`
    }

    return config;

});


export const getActivities = async () => {
    return api.get("/api/activities")
}

export const addActivity = async (activity) => {
    return api.post("/api/activities", activity)
}

export const getActivityById = async (id) => {
    return api.get(`/api/activities/${id}`)
}