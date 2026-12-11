// src/utils/formatters.js
// Các hàm tiện ích định dạng tiền tệ, ngày giờ chuẩn Việt Nam (Asia/Ho_Chi_Minh)

export const formatCurrency = (amount) => {
  if (amount === undefined || amount === null) return "0 đ";
  return new Intl.NumberFormat("vi-VN", {
    style: "currency",
    currency: "VND",
  }).format(amount);
};

export const formatDateVN = (dateInput) => {
  if (!dateInput) return "";
  const date = new Date(dateInput);
  return date.toLocaleDateString("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
};

export const formatDateTimeVN = (dateInput) => {
  if (!dateInput) return "--:--";
  const date = new Date(dateInput);
  return date.toLocaleTimeString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
};

export const formatTimeVN = (dateInput) => {
  if (!dateInput) return "--:--";
  if (
    typeof dateInput === "string" &&
    dateInput.length === 8 &&
    dateInput.includes(":")
  ) {
    // Trường hợp là chuỗi "08:00:00"
    return dateInput.substring(0, 5);
  }
  const date = new Date(dateInput);
  return date.toLocaleTimeString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
  });
};

export const calculateDurationHours = (checkIn, checkOut) => {
  if (!checkIn || !checkOut) return 0;
  const inTime = new Date(checkIn).getTime();
  const outTime = new Date(checkOut).getTime();
  const diffMs = outTime - inTime;
  if (diffMs <= 0) return 0;
  return Number((diffMs / (1000 * 60 * 60)).toFixed(2));
};

export const formatDuration = (totalHours) => {
  if (!totalHours || totalHours <= 0) return "0 giờ";
  const hours = Math.floor(totalHours);
  const minutes = Math.round((totalHours - hours) * 60);
  if (minutes === 0) return `${hours} giờ`;
  if (hours === 0) return `${minutes} phút`;
  return `${hours}h ${minutes}p`;
};
