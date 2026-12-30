import {hideOverlay, showOverlay} from "../utils";

const throbber = document.querySelector(".throbber") as HTMLElement;

export function startLoading() {
    showOverlay(throbber)
}

export function stopLoading() {
    hideOverlay(throbber)
}