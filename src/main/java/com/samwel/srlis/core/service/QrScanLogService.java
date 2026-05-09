package com.samwel.srlis.core.service;

public interface QrScanLogService {

    /**
     * PA-03: Persist a scan log entry and return a unique scan reference (TC-PA03-02).
     *
     * @param licenceNumber the licence number that was scanned
     * @param ipAddress     IP of the scanning device (for audit)
     * @return a short unique scan reference string e.g. "SCN-00042"
     */
    String log(String licenceNumber, String ipAddress);
}
