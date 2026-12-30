import {saveObject, saveString, showOverlay} from "../utils";
import {clearScriptFromStorage, CONTENT_STORAGE_KEY, NAME_STORAGE_KEY, promptSave, script} from "../editor/state";

const errorDiv = document.querySelector(".error") as HTMLElement
const details = errorDiv.querySelector(".details") as HTMLElement

export function showError(e: any) {
    console.error(e)
    details.innerText = e.stack!;
    showOverlay(errorDiv)
}

const buttonActions = errorDiv.querySelector(".button.actions") as HTMLElement;

const reset = buttonActions.querySelector(".reset") as HTMLButtonElement;
reset.addEventListener("click", () => {
    clearScriptFromStorage();
    window.location.reload();
})

const backup = buttonActions.querySelector(".backup") as HTMLButtonElement;
backup.addEventListener("click", (e) => {
    if (script != null)
        promptSave(e)
    else {
        let savedName = localStorage.getItem(NAME_STORAGE_KEY);
        let savedScript = localStorage.getItem(CONTENT_STORAGE_KEY);
        if (savedScript && savedName) saveString(savedScript, savedName, e);
    }
})

const refresh = buttonActions.querySelector(".refresh") as HTMLButtonElement;
refresh.addEventListener("click", (_) => window.location.reload());