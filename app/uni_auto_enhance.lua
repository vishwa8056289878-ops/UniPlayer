-- UniPlayer Lua Runtime Auto-Enhancer Hook
local mp = require("mp")

mp.register_event("file-loaded", function()
    local h = mp.get_property_number("height", 0)
    if h > 0 and h <= 720 then
        mp.set_property("deband", "yes")
        mp.set_property_number("deband-iterations", 2)
    end
end)
