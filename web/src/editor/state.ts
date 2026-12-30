import {Script} from "../script/script";
import {saveObject} from "../utils";

export let loadedScripts: Script[] = [];
export let script: Script;

export function addScript(newScript: Script) {
    loadedScripts.push(newScript);

    if (!script) script = newScript;
}

export function promptLoad(event: KeyboardEvent) {
    const input = document.createElement('input');

    input.type = "file";
    input.accept = "text/plain,.luv";
    input.onchange = e => {
        let target = e.target as HTMLInputElement;
        if (!target?.files) return;

        let file = target.files[0];
        let reader = new FileReader();
        reader.readAsText(file,'UTF-8');

        reader.onload = readerEvent => {
            try {
                let target = readerEvent.target?.result;
                let data = JSON.parse(target as string);

                let newScript = Script.fromJson(file.name, data);
                loadedScripts.push(newScript);
                script = newScript;
            } catch (e) {
                throw e;
            }
        }
    };

    input.click();
    event.preventDefault();
}

export function promptSave(event: Event) {
    saveObject(script.serialize(), script.name, event);
}

export const NAME_STORAGE_KEY = "script_name";
export const CONTENT_STORAGE_KEY = "script";
export function initState() {
    // Try to retrieve autosave script
    let savedName = localStorage.getItem(NAME_STORAGE_KEY);
    let savedScript = localStorage.getItem(CONTENT_STORAGE_KEY);
    if (savedScript) {
        try {
            let parsed = Script.fromJson(savedName ?? "script.luv", JSON.parse(savedScript))
            addScript(parsed)
        } catch (_) {}
    }

    // If script didn't load for either parsing error or lack of one
    if (!script) addScript(Script.newScript());

    // Autosave
    // TODO: Maybe save on script change or on page close?
    setInterval(saveScriptToStorage, 5000);

    // Keyboard shortcuts
    window.addEventListener('keydown', (event) => {
        if (!event.ctrlKey) return;

        switch (event.key) {
            case 'o': {
                promptLoad(event);
                break
            }
            case 's': {
                promptSave(event);
                break;
            }
        }
    })
}

export function saveScriptToStorage() {
    localStorage.setItem(NAME_STORAGE_KEY, script.name);
    localStorage.setItem(CONTENT_STORAGE_KEY, JSON.stringify(script.serialize()));
}

export function clearScriptFromStorage() {
    localStorage.removeItem(NAME_STORAGE_KEY)
    localStorage.removeItem(CONTENT_STORAGE_KEY)
}