export type DeviceType = "CPE" | "ROUTER" | "SWITCH" | "ACCESS_POINT" | "FIREWALL" | "ONT";
export type DeviceStatus = "ONLINE" | "OFFLINE" | "DEGRADED";

export interface DeviceSummary {
  id: string;
  deviceName: string;
  deviceType: DeviceType;
  host: string;
  location: string;
  registeredAt: string;
  currentStatus: DeviceStatus | null;
  lastReportAt: string | null;
  stale: boolean;
}

export interface StatusReport {
  timestamp: string;
  status: DeviceStatus;
  message: string | null;
}

export interface DeviceDetail extends DeviceSummary {
  recentReports: StatusReport[];
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080/api";

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options?.headers || {})
    },
    cache: "no-store"
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request failed with status ${response.status}`);
  }

  return response.json() as Promise<T>;
}

export function listDevices() {
  return request<DeviceSummary[]>("/devices");
}

export function getDevice(id: string) {
  return request<DeviceDetail>(`/devices/${id}`);
}

export function registerDevice(payload: {
  deviceName: string;
  deviceType: DeviceType;
  host: string;
  location: string;
}) {
  return request<DeviceSummary>("/devices", {
    method: "POST",
    body: JSON.stringify(payload)
  });
}

export function updateDevice(
  deviceId: string,
  payload: { deviceName: string; deviceType: DeviceType; host: string; location: string }
) {
  return request<DeviceSummary>(`/devices/${deviceId}`, {
    method: "PATCH",
    body: JSON.stringify(payload)
  });
}

export function submitStatusReport(
  deviceId: string,
  payload: { status: DeviceStatus; message?: string; timestamp?: string }
) {
  return request<StatusReport>(`/devices/${deviceId}/status-reports`, {
    method: "POST",
    body: JSON.stringify(payload)
  });
}
