export const request = async (path, options = {}) => {
  const response = await fetch("/api" + path, {
    credentials: "include", ...options,
    headers: { "Content-Type": "application/json", ...options.headers },
  });
  const data = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error(data?.message || "Request failed (" + response.status + ")");
  return data;
};
export const cash = (value) => new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }).format(Number(value || 0));
export const localToday = () => {
  const date = new Date();
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 10);
};
export const prettyDate = (value, options = { day: "numeric", month: "short", year: "numeric" }) =>
  value ? new Intl.DateTimeFormat("en-IN", options).format(new Date(value + "T00:00:00")) : "—";
export const titleCase = (value = "") => value.toLowerCase().replaceAll("_", " ").replace(/\b\w/g, (letter) => letter.toUpperCase());
