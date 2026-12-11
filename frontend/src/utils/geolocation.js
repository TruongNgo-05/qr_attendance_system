export function getLocation({ precise = true } = {}) {
  return new Promise((resolve, reject) => {
    if (!window.isSecureContext || !navigator.geolocation) {
      reject(new Error("Cần HTTPS hoặc localhost và quyền vị trí để chấm công.")); return;
    }
    let watch, timer, done = false, best;
    const finish = (error, result) => {
      if (done) return; done = true;
      clearTimeout(timer); if (watch !== undefined) navigator.geolocation.clearWatch(watch);
      error ? reject(error) : resolve(result);
    };
    timer = setTimeout(() => finish(new Error(best ? `GPS đang sai số khoảng ${Math.ceil(best.accuracyMeters)}m, chưa đủ chính xác 5m. Bật vị trí chính xác rồi thử lại.` : "Chưa lấy được GPS. Kiểm tra quyền vị trí và thử lại.")), 20000);
    watch = navigator.geolocation.watchPosition(position => {
      const p = { latitude: position.coords.latitude, longitude: position.coords.longitude, accuracyMeters: position.coords.accuracy };
      if (!best || p.accuracyMeters < best.accuracyMeters) best = p;
      if (!precise || (p.accuracyMeters > 0 && p.accuracyMeters <= 5)) finish(null, p);
    }, error => finish(new Error(error.code === 1 ? "Bạn chưa cho phép truy cập vị trí. Hãy cấp quyền GPS." : "Không lấy được GPS. Bật vị trí và thử lại.")), { enableHighAccuracy: true, maximumAge: 0, timeout: 20000 });
  });
}
