-- UniPlayer Lua Universal 4K HEVC & SDH Guard
local mp = require("mp")

mp.register_event("file-loaded", function()
    local w = mp.get_property_number("width", 0)
    local h = mp.get_property_number("height", 0)
    -- Keep 4K playback ultra-smooth by disabling heavy deband automatically on 4K
    if w >= 3800 or h >= 2000 then
        mp.set_property("hdr-compute-peak", "no")
        mp.set_property("vd-lavc-fast", "yes")
    end
end)
