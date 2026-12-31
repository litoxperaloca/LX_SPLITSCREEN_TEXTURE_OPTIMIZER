--[[
    LX_SPLITSCREEN_TEXTURE_OPTIMIZER - la única opción (Opciones -> Mods).
    Acá solo se muestra y se guarda: Loading.java la lee de ModOptions.ini al cargar la primera textura.
]]

if not PZAPI or not PZAPI.ModOptions then return end

local opts = PZAPI.ModOptions:create("LXTextureOptimizer", getText("UI_LXTO_name"))
if type(lxto_isLoaded) ~= "function" then opts:addDescription(getText("UI_LXTO_no_java")) end
opts:addTickBox("cap", getText("UI_LXTO_cap"), true)
opts:addDescription(getText("UI_LXTO_desc")) -- a la vista y no en un tooltip: con mando no se ven
