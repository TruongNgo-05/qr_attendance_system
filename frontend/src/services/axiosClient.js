import axios from "axios";
const client = axios.create({
  baseURL: (import.meta.env.VITE_API_URL || "/api").replace(/\/$/, ""),
  timeout: 20000,
  headers: { "Content-Type": "application/json" },
});
client.interceptors.request.use((c) => {
  const t = sessionStorage.getItem("access_token");
  if (t) c.headers.Authorization = "Bearer " + t;
  return c;
});
client.interceptors.response.use(
  (r) => {
    const b = r.data;
    if (b && typeof b === "object" && "success" in b) {
      if (!b.success) throw new Error(b.message || "Không xử lý được yêu cầu");
      return b.data ?? null;
    }
    return b;
  },
  (e) => {
    if (e.response?.status === 401) {
      sessionStorage.removeItem("access_token");
      window.dispatchEvent(new Event("auth-expired"));
    }
    return Promise.reject(
      new Error(
        e.response?.data?.message || e.message || "Không kết nối được máy chủ",
      ),
    );
  },
);
export default client;
