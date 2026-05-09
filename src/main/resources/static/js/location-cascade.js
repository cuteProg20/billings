$(document).ready(function () {
    const regionSelect   = $("#regionId");
    const districtSelect = $("#districtId");
    const councilSelect  = $("#councilId");
    const wardSelect     = $("#wardId");
    const streetSelect   = $("#streetId");

    function resetSelect(elem, placeholder) {
        elem.html(`<option value="">${placeholder}</option>`).prop("disabled", true);
    }

    function loadData(url, targetElem, placeholder, nextCall = null, initialVal = null) {
        // Skip if no valid region/district/etc ID
        if (!url.includes('//') && !url.includes('undefined') && $(regionSelect).val()) {
            fetch(url)
                .then(res => {
                    if (!res.ok) throw new Error(`HTTP ${res.status}`);
                    return res.json();
                })
                .then(data => {
                    targetElem.prop("disabled", false).empty();
                    targetElem.append(`<option value="">${placeholder}</option>`);

                    data.forEach(item => {
                        const id = item.districtId || item.councilId || item.wardId || item.streetId || item.id;
                        const name = item.name || item.regionName || "Unnamed";
                        targetElem.append(new Option(name, id));
                    });

                    if (initialVal) targetElem.val(initialVal);
                    if (nextCall) nextCall();
                })
                .catch(err => {
                    console.error("Cascade load error:", err, url);
                    resetSelect(targetElem, placeholder);
                });
        } else {
            resetSelect(targetElem, placeholder);
        }
    }

    // Change listeners
    regionSelect.on("change", function () {
        const val = $(this).val();
        loadData(`/api/districts/by-region/${val}`, districtSelect, "-- Select District --");
        resetSelect(councilSelect, "-- Select Council --");
        resetSelect(wardSelect,     "-- Select Ward --");
        resetSelect(streetSelect,   "-- Select Street --");
    });

    districtSelect.on("change", function () {
        const val = $(this).val();
        loadData(`/api/councils/by-district/${val}`, councilSelect, "-- Select Council --");
        resetSelect(wardSelect,   "-- Select Ward --");
        resetSelect(streetSelect, "-- Select Street --");
    });

    councilSelect.on("change", function () {
        const val = $(this).val();
        loadData(`/api/wards/by-council/${val}`, wardSelect, "-- Select Ward --");
        resetSelect(streetSelect, "-- Select Street --");
    });

    wardSelect.on("change", function () {
        const val = $(this).val();
        loadData(`/api/streets/by-ward/${val}`, streetSelect, "-- Select Street --");
    });

    // -------------------------------
    //        Edit / Pre-fill mode
    // -------------------------------
    const initRegion  = regionSelect.val();
    const initDistrict = districtSelect.data("initial") || districtSelect.val();
    const initCouncil  = councilSelect.data("initial")  || councilSelect.val();
    const initWard     = wardSelect.data("initial")     || wardSelect.val();
    const initStreet   = streetSelect.data("initial")   || streetSelect.val();

    if (initRegion) {
        loadData(`/api/districts/by-region/${initRegion}`, districtSelect, "-- Select District --", () => {
            if (initDistrict) {
                districtSelect.val(initDistrict);
                loadData(`/api/councils/by-district/${initDistrict}`, councilSelect, "-- Select Council --", () => {
                    if (initCouncil) {
                        councilSelect.val(initCouncil);
                        loadData(`/api/wards/by-council/${initCouncil}`, wardSelect, "-- Select Ward --", () => {
                            if (initWard) {
                                wardSelect.val(initWard);
                                loadData(`/api/streets/by-ward/${initWard}`, streetSelect, "-- Select Street --", () => {
                                    if (initStreet) {
                                        streetSelect.val(initStreet);
                                    }
                                });
                            }
                        });
                    }
                });
            }
        });
    }
});