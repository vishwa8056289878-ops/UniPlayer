-- UniPlayer v6 Lightweight 4K Guard (Never resets hwdec or audio)
local mp = require("mp")

mp.register_event("file-loaded", function()
    local w = mp.get_property_number("width", 0)
    local h = mp.get_property_number("height", 0)
    if w >= 3800 or h >= 2000 then
        mp.set_property("hdr-compute-peak", "no")
    end
end)
