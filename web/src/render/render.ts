import {flavors} from "@catppuccin/palette";
import {FONT, SMALL_FONT} from "./font";
import {Argument, Node} from "../script/node";
import {script} from "../editor/state";
import {DEFINITIONS, InputController, lookupColor, NodeShapeConnectivity, Part} from "../script/definitions";
import {lookupForGroup, lookupForNode, lookupForOption, lookupGroupName} from "../editor/translations";
import {Id, pointInBounds, Rectangle} from "../utils";
import {draggingNode, initEditor, isDraggingNode, tickEditor} from "../editor/editor";
import {relightColor, intArrayToString} from "./color";
import {showError} from "./error";

let flavor = flavors.mocha.colors;

export const canvas = document.querySelector("canvas")!;
const ctx = canvas.getContext("2d")!;

if (!ctx || !canvas) throw new Error("Unable to create canvas context");

function initCanvas() {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
}

// Utility functions
function fillColor(color: string) {
    ctx.fillStyle = color;
}

function strokeColor(color: string) {
    ctx.strokeStyle = color;
}

function resetFont() {
    ctx.font = FONT;
}

function smallFont() {
    ctx.font = SMALL_FONT;
}

function fontAlignment(align: CanvasTextAlign = "left", baseline: CanvasTextBaseline = "top") {
    ctx.textAlign = align;
    ctx.textBaseline = baseline;
}

function textHeight(metrics: TextMetrics) {
    return metrics.actualBoundingBoxAscent + metrics.actualBoundingBoxDescent;
}

const NOTCH_WIDTH = 20;
const NOTCH_DEPTH = 4;
function notchedRect(x: number, y: number, width: number, height: number, topX: number, bottomX: number, fill: boolean = true) {
    function indent(inX: number, inY: number, reverse: boolean = false) {
        let notchStart = x + inX;
        let notchEnd = notchStart + NOTCH_WIDTH;

        if (reverse) { [notchStart, notchEnd] = [notchEnd, notchStart] }

        let notchY = inY + NOTCH_DEPTH;
        ctx.lineTo(notchStart, inY)
        ctx.lineTo(notchStart, notchY);
        ctx.lineTo(notchEnd, notchY);
        ctx.lineTo(notchEnd, inY);
    }

    let endX = x + width;
    let endY = y + height;
    ctx.beginPath();

    ctx.moveTo(x, y);
    if (topX != 0) {
        indent(topX, y)
    }

    ctx.lineTo(endX, y);
    ctx.lineTo(endX, endY);

    if (bottomX != 0) {
        indent(bottomX, endY, true)
    }

    ctx.lineTo(x, endY);
    ctx.lineTo(x, y)

    if (fill)
        ctx.fill();
    else
        ctx.stroke()
}

function notchedRectOutlined(x: number, y: number, width: number, height: number, topX: number, bottomX: number) {
    notchedRect(x, y, width, height, topX, bottomX, true);
    notchedRect(x, y, width, height, topX, bottomX, false);
}

function strokeAndFillRect(x: number, y: number, width: number, height: number) {
    ctx.fillRect(x, y, width, height);
    ctx.strokeRect(x, y, width, height);
}

function strokeAndFillText(text: string, x: number, y: number, strokeColor: string, fillColor: string) {
    ctx.strokeStyle = strokeColor;
    ctx.strokeText(text, x, y);

    ctx.fillStyle = fillColor;
    ctx.fillText(text, x, y);
}

export function setCursor(cursor: string) {
    canvas.style.cursor = cursor;
}

// For culling
function isOnScreen(rect: Rectangle) {
    let x = rect.x + script.camera[0];
    let y = rect.y + script.camera[1];

    let x2 = x + rect.width;
    let y2 = y + rect.height;

    return x2 >= 0 && x <= canvas.width && y <= canvas.height && y2 >= 0
}

// Hold mouse state for immediate mode stuff
export let canvasMouseX = 0;
export let canvasMouseY = 0;

let workMouseX = 0;
let workMouseY = 0;

// Editor logic stuff
export let hoveredNode: Node | null = null;
export let hoveredFieldRect: Rectangle | null;
export let hoveredField: Part | null = null;
export let hoveredFieldController: InputController | null;

const MAX_HOOK_DISTANCE = 32;
let closestHookPointDist = Infinity;
let closestHookPointPos = [0, 0];
export let closestHookNode: Node | null = null;
export let closestHookFieldName: string | null = null;
export let innerHookStack = -1;

function compareHookPoint(x: number, y: number, node: Node, stack: number = -1, fieldName: string | null = null) {
    if (!draggingNode || node === draggingNode || draggingNode.definition.shape === "start" || node.template || xInToolbox(x + script.camera[0])) return;

    let isHookedInput = node.definition.shape === "input";
    let isDraggedInput = draggingNode.definition.shape === "input";
    if ((!isDraggedInput && fieldName) || (isHookedInput && !fieldName)) return;

    let [nx, ny] = isDraggedInput ?
        [workMouseX, workMouseY] :
        [draggingNode.renderBB.x, draggingNode.renderBB.y];

    let distance = Math.hypot(
        nx - x,
        ny - y
    )
    if (distance > MAX_HOOK_DISTANCE || distance > closestHookPointDist) return;

    closestHookPointPos = [x, y];
    closestHookPointDist = distance;
    closestHookNode = node;
    closestHookFieldName = fieldName;
    innerHookStack = stack;
}

// Rendering
const NODE_PADDING_WIDTH = 8;
const NODE_PADDING_HEIGHT = 6;

const doublePaddingW = NODE_PADDING_WIDTH * 2;
const doublePaddingH = NODE_PADDING_HEIGHT * 2;

const PART_MARGIN = 8;

const FIELD_MIN_WIDTH = 64;
const FIELD_HEIGHT = 24;
const FIELD_PADDING = 12;

const SUBSTACK_INDENT = 16;
const SUBSTACK_EMPTY_SLOT_HEIGHT = 28;
const SUBSTACK_TAIL_HEIGHT = 24;
const SUBSTACK_TAIL_OVERHANG = 32;

function getStackDimensions(root: Node, recalculate: boolean = true): [number, number] {
    let width = 0
    let height = 0;
    let current: Node | undefined = root;
    while (current) {
        if (recalculate) calculateSizes(current);
        width = Math.max(width, current.renderBB.width);
        height += current.renderBB.height;

        current = script.lookupNode(current.next);
    }

    return [width, height];
}

function calculateFieldWidth(opcode: Id, part: Part, arg: Argument): number {
    let text = getArgText(opcode, part, arg);
    let contentMetrics = ctx.measureText(text);

    return Math.max(contentMetrics.width, FIELD_MIN_WIDTH) + FIELD_PADDING;
}

function getArgText(opcode: Id, part: Part, arg: Argument) {
    if (part.type === "input") return arg.value === null ? "" : arg.value;

    return lookupForOption(opcode, part.id, arg.value) + " ⏷";
}

function calculateSizes(root: Node) {
    let width = doublePaddingW;
    let height = 0;

    let definition = root.definition;

    function handleInnerNode(node: Node) {
        calculateSizes(node);

        width += node.renderBB.width;
        height = Math.max(height, node.renderBB.height + doublePaddingH);
    }

    for (let part of definition.description) {
        switch (part.type) {
            case "label": {
                resetFont();
                let content = lookupForNode(root.opcode, part.id);
                let contentMetrics = ctx.measureText(content);

                height = Math.max(height, textHeight(contentMetrics) + doublePaddingH);
                width += contentMetrics.width;
                break
            }
            case "option":
            case "input": {
                let arg = root.args.get(part.id)!;

                if (arg.resolved) {
                    let fWidth = calculateFieldWidth(root.opcode, part, arg);
                    width += fWidth;
                    height = Math.max(height, FIELD_HEIGHT + doublePaddingH);
                } else {
                    let node = script.lookupNode(arg.value)!;
                    handleInnerNode(node);
                }
                break
            }
            case "template": {
                let tNode = root.getTemplate(part);
                handleInnerNode(tNode);

                break;
            }
        }
        width += PART_MARGIN;
    }
    width -= PART_MARGIN;

    root.titleBB.setSize(width, height);

    // Nodes with inner nodes
    for (let n = 0; n < definition.substacks; n++) {
        height += SUBSTACK_TAIL_HEIGHT;

        let substack = root.getSubstack(script, n);
        if (substack) {
            let [cWidth, cHeight] = getStackDimensions(substack);
            width = Math.max(width, cWidth + SUBSTACK_INDENT + SUBSTACK_TAIL_OVERHANG)
            height += cHeight;
        } else {
            height += SUBSTACK_EMPTY_SLOT_HEIGHT;
        }
    }

    root.renderBB.setSize(width, height);
}

const NOTCH_OFFSET = 12;
export function renderFullNode(root: Node) {
    let definition = root.definition;
    let isDraggedInput = draggingNode?.definition.shape === "input";

    let cx = root.renderBB.x + NODE_PADDING_WIDTH;
    let y = root.renderBB.y;

    let color = lookupColor(root.opcode.namespace)
    let colorString = intArrayToString(color);

    let blockWidth = root.renderBB.width;
    let substack = null;

    // Handle any immediate state
    let testMouseX = root.toolbox ? canvasMouseX : workMouseX;
    let testMouseY = root.toolbox ? canvasMouseY : workMouseY;
    if (root.renderBB.isInside(testMouseX, testMouseY) && !shouldDeferToToolbox(root, canvasMouseX)) {
        hoveredNode = root;
        hoveredField = null;
        hoveredFieldController = null;
    }

    let outlineColorString = intArrayToString(relightColor(color, false ? 0.95 : 0.9));

    let endOfTitleY = root.renderBB.y + root.titleBB.height;
    if (isDraggingNode && !isDraggedInput) {
        compareHookPoint(root.renderBB.x, root.renderBB.y + root.renderBB.height, root)
    }

    // Handle child nodes
    let workingY = endOfTitleY;
    let innerX = root.renderBB.x + SUBSTACK_INDENT;
    let substackY = []
    for (let n = 0; n < definition.substacks; n++) {
        if (!isDraggedInput) compareHookPoint(innerX, workingY, root, n)

        substack = root.getSubstack(script, n);
        if (substack) {
            let [_, height] = getStackDimensions(substack, false);
            drawNodeStack(substack, innerX, workingY);
            workingY += height;
        } else {
            workingY += SUBSTACK_EMPTY_SLOT_HEIGHT;
        }

        substackY.push(workingY);
        workingY += SUBSTACK_TAIL_HEIGHT;
    }

    // Render self
    fillColor(colorString);
    strokeColor(outlineColorString);

    if (definition.shape !== "input") {
        let connectivity  = NodeShapeConnectivity[definition.shape];
        let topNotch = connectivity.top ? NOTCH_OFFSET : 0;
        let bottomNotch = connectivity.bottom ? NOTCH_OFFSET + (root.mayHaveSubstacks() ? SUBSTACK_INDENT : 0) : 0;
        // Block background
        notchedRectOutlined(
            root.renderBB.x, root.renderBB.y, blockWidth, root.titleBB.height, topNotch, bottomNotch);

        for (let yi = 0; yi < substackY.length; yi++) {
            let isLast = yi === substackY.length - 1;
            let y = substackY[yi];

            notchedRectOutlined(root.renderBB.x, y, root.renderBB.width, SUBSTACK_TAIL_HEIGHT,
                bottomNotch,
                isLast ? topNotch : topNotch + SUBSTACK_INDENT);
        }

        if (root.mayHaveSubstacks()) {
            let tailHeight = root.renderBB.height - root.titleBB.height - SUBSTACK_TAIL_HEIGHT + 2;
            let tailY = endOfTitleY - 1;
            fillColor(outlineColorString);
            ctx.fillRect(root.renderBB.x - 1, tailY, SUBSTACK_INDENT + 2, tailHeight)
            fillColor(colorString);
            ctx.fillRect(root.renderBB.x + 1, tailY, SUBSTACK_INDENT - 2, tailHeight)

            // this is literally just to cover up the border between each tail thing
            substackY.forEach(y => {
                ctx.fillRect(innerX - 2, y + 1, 4, SUBSTACK_TAIL_HEIGHT - 2)
            })
        }
    } else {
        // Input background
        strokeAndFillRect(root.renderBB.x, root.renderBB.y - 2, blockWidth, root.renderBB.height + 4);
    }

    for (let part of definition.description) {
        switch (part.type) {
            case "label": {
                // TODO: Cache text width?
                let content = lookupForNode(root.opcode, part.id);
                let contentMetrics = ctx.measureText(content);

                fillColor(flavor.crust.hex);
                fontAlignment("left", "middle")
                ctx.fillText(content, cx, y + root.titleBB.height / 2);
                cx += contentMetrics.width;
                break;
            }
            case "option":
            case "input": {
                let isOption = part.type === "option";
                let arg = root.args.get(part.id)!;
                if (arg.resolved) {
                    let fWidth = calculateFieldWidth(root.opcode, part, arg);

                    let fy = y + ((root.titleBB.height - FIELD_HEIGHT) / 2);
                    fillColor(isOption ? colorString : flavor.text.hex);
                    strokeColor(isOption ? outlineColorString : flavor.subtext0.hex);

                    strokeAndFillRect(cx, fy, fWidth, FIELD_HEIGHT);

                    fillColor(flavor.crust.hex);
                    fontAlignment("center", "middle")
                    let tx = cx + (fWidth / 2);
                    let ty = fy + (FIELD_HEIGHT / 2);
                    ctx.fillText(getArgText(root.opcode, part, arg), tx, ty)

                    let fieldRect = new Rectangle(cx, fy, fWidth, FIELD_HEIGHT);
                    if (!root.template && fieldRect.isInside(workMouseX, workMouseY) && !shouldDeferToToolbox(root, canvasMouseX)) {
                        hoveredField = part;
                        hoveredFieldRect = fieldRect;
                        hoveredFieldController = part.type === "input" ? part.controller : InputController.SELECT;
                    }

                    if (!draggingNode?.isPartOfSelf(root)) compareHookPoint(tx, ty, root, -1, part.id);

                    cx += fWidth;
                } else {
                    let node = script.lookupNode(arg.value)!;
                    node.renderBB.x = cx;
                    node.renderBB.y = y + ((root.titleBB.height - node.renderBB.height) / 2);
                    renderFullNode(node);
                    cx += node.renderBB.width;
                }

                break;
            }
            case "template": {
                let tNode = root.getTemplate(part);
                tNode.renderBB.x = cx;
                tNode.renderBB.y = y + ((root.titleBB.height - tNode.renderBB.height) / 2);
                renderFullNode(tNode);
                cx += tNode.renderBB.width;

                break;
            }
        }
        cx += PART_MARGIN;
    }
}

// Returns height of stack
function drawNodeStack(root: Node, x: number, y: number): number {
    let cy = y;
    let current: Node | undefined = root;
    while (current != null) {
        current.renderBB.x = x;
        current.renderBB.y = cy;

        calculateSizes(current);
        if (isOnScreen(current.renderBB)) renderFullNode(current);

        cy += current.renderBB.height;

        current = script.lookupNode(current.next);
    }

    return cy - y;
}

function drawHookIndicator() {
    if (!closestHookNode) return

    fontAlignment("right", "middle")

    let [x, y] = closestHookPointPos;
    strokeAndFillText("→",
        x - 4,
        y,
        flavor.crust.hex,
        flavor.text.hex);
}

export const MINIMIZED_TOOLBOX_WIDTH = 80;
let toolboxWidth = MINIMIZED_TOOLBOX_WIDTH;
const TOOLBOX_NODES: Map<string, Map<string, Node[]>> = new Map();
function initToolbox() {
    for (let group in DEFINITIONS) {
        let definitionsInGroup = DEFINITIONS[group];

        let categories = new Map<string, Node[]>();

        for (let path in definitionsInGroup) {
            if (path.startsWith("_")) continue
            let opcode = new Id(group, path);
            let node = Node.defaultOf(opcode, true);
            let defaults: Node[] = categories.getOrInsertComputed(node.definition.category ?? group, () => new Array<Node>());

            calculateSizes(node);
            defaults.push(node);
        }

        categories.forEach((value) => {
            value.sort((a, b) => a.definition.placement - b.definition.placement)
        })

        TOOLBOX_NODES.set(group, categories)
    }
}

export function xInToolbox(x: number) {
    return x < toolboxWidth
}

function shouldDeferToToolbox(node: Node, x: number) {
    if (node.template) return false;

    return xInToolbox(x);
}

const GROUP_ICON_INSET = 24;
const ICON_SIZE = MINIMIZED_TOOLBOX_WIDTH - (GROUP_ICON_INSET * 2);
const TEXT_MARGIN = 8;
const GROUP_ICON_MARGIN = 24;
const GROUP_BUTTON_HEIGHT = ICON_SIZE + TEXT_MARGIN + GROUP_ICON_MARGIN;

const TOOLBOX_NODE_MARGIN = 24;

export let selectedToolboxGroup: string | null = null;
export let hoveredToolboxGroup: string | null = null;
let toolboxScrollY: number = 0;
let toolboxHeight: number = 0;

export function scrollToolbox(delta: number) {
    toolboxScrollY = Math.min(Math.max(toolboxScrollY + delta, 0), Math.max(canvas.height, toolboxHeight) - canvas.height)
}

function drawToolbox() {
    fillColor(flavor.base.hex)
    ctx.fillRect(0, 0, toolboxWidth, canvas.height);

    smallFont()
    fontAlignment("center", "top")
    let tx = MINIMIZED_TOOLBOX_WIDTH / 2;
    let y = GROUP_ICON_INSET;

    toolboxWidth = MINIMIZED_TOOLBOX_WIDTH;

    // Draw toolbox groups
    for (let group in DEFINITIONS) {
        let name = lookupGroupName(group)
        let color = lookupColor(group)
        let colorAsString = intArrayToString(color);

        if (pointInBounds(0, y, MINIMIZED_TOOLBOX_WIDTH, GROUP_BUTTON_HEIGHT, canvasMouseX, canvasMouseY)) {
            hoveredToolboxGroup = group;
        }

        fillColor(colorAsString)
        strokeColor(group === selectedToolboxGroup ?
            flavor.text.hex :
            group === hoveredToolboxGroup ? flavor.subtext0.hex : colorAsString);
        strokeAndFillRect(GROUP_ICON_INSET, y, ICON_SIZE, ICON_SIZE)

        y += ICON_SIZE + TEXT_MARGIN;
        ctx.fillText(name, tx, y)

        y += GROUP_ICON_MARGIN;
    }

    resetFont()

    strokeColor(flavor.surface0.hex)

    ctx.beginPath();
    ctx.moveTo(MINIMIZED_TOOLBOX_WIDTH, 0);
    ctx.lineTo(MINIMIZED_TOOLBOX_WIDTH, canvas.height);
    ctx.stroke();

    if (!selectedToolboxGroup) return;

    // Render toolbox nodes
    let x = MINIMIZED_TOOLBOX_WIDTH + TOOLBOX_NODE_MARGIN;
    toolboxWidth += TOOLBOX_NODE_MARGIN
    y = TOOLBOX_NODE_MARGIN - toolboxScrollY;
    let maxNodeWidth = 0;

    let nodesForGroup = TOOLBOX_NODES.get(selectedToolboxGroup)!;
    for (let [category, nodes] of nodesForGroup) {
        fontAlignment("left", "top")
        fillColor(flavor.text.hex);
        let categoryText = lookupForGroup(selectedToolboxGroup, category);
        ctx.fillText(categoryText, x, y)
        y += 32;

        for (let node of nodes) {
            if (node.definition.hidden) continue;

            node.renderBB.setPos(x, y);
            renderFullNode(node);

            maxNodeWidth = Math.max(maxNodeWidth, node.renderBB.width);
            y += node.renderBB.height;
            y += TOOLBOX_NODE_MARGIN;
        }
    }

    toolboxWidth += maxNodeWidth + TOOLBOX_NODE_MARGIN;
    toolboxHeight = y + toolboxScrollY;

    strokeColor(flavor.surface0.hex)
    ctx.beginPath();
    ctx.moveTo(toolboxWidth, 0);
    ctx.lineTo(toolboxWidth, canvas.height);
    ctx.stroke();
}

export function selectToolboxGroup() {
    toolboxScrollY = 0;
    selectedToolboxGroup = hoveredToolboxGroup == selectedToolboxGroup ? null : hoveredToolboxGroup;
}

// I don't like this, but just drawing the lines myself was too slow
const GRID_SIZE = 32;
function updateBackground() {
    let xOffset = script.camera[0] % GRID_SIZE;
    let yOffset = script.camera[1] % GRID_SIZE;
    document.body.style.backgroundPosition = `${xOffset}px ${yOffset}px`;
}


function cameraSpace() {
    ctx.translate(script.camera[0], script.camera[1]);
}

function canvasSpace() {
    ctx.translate(-script.camera[0], -script.camera[1]);
}

function draw() {
    let frameStart = performance.now();

    // Reset rendering
    resetFont();
    fontAlignment();
    ctx.lineWidth = 2;
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    cameraSpace()

    // Reset immediate state
    hoveredField = null;
    hoveredNode = null;

    closestHookPointDist = Infinity
    closestHookNode = null
    closestHookFieldName = null;
    innerHookStack = -1

    hoveredToolboxGroup = null;

    // Render stuff
    let renderables = Array.from(script.nodes.values())
        .filter(n => !n.parent)
        .filter(n => n !== draggingNode)
        .sort((a, b) => a.lastModified - b.lastModified);
    for (let node of renderables) {
        drawNodeStack(node, node.renderBB.x, node.renderBB.y);
    }

    canvasSpace();

    // Toolbox
    drawToolbox()

    // Handle dragging, clicking, etc.
    tickEditor()

    if (draggingNode) {
        cameraSpace()
        drawNodeStack(draggingNode, draggingNode.renderBB.x, draggingNode.renderBB.y);
        drawHookIndicator();
        canvasSpace()
    }


    // Debugging information
    let frameDelta = performance.now() - frameStart;
    resetFont()
    fontAlignment("right", "top");

    const debugLines: [string, string][] = [
        [flavor.text.hex, `${frameDelta.toFixed(1)}ms`],
        [flavor.red.hex, `${script.name}`],
        [flavor.yellow.hex, "N: " + (hoveredNode != null ? (<Node> hoveredNode).id : "[no hover]")],
        [flavor.yellow.hex, "F: " + (hoveredField != null ? (<Part> hoveredField).id : "[no field]")],
        [flavor.green.hex, `R: ${canvasMouseX}, ${canvasMouseY}`],
        [flavor.green.hex, `C: ${script.camera[0]}, ${script.camera[1]}`],
        [flavor.blue.hex, `${closestHookNode} (${closestHookPointDist}px)`],
        [flavor.mauve.hex, `G: ${hoveredToolboxGroup}`],
        [flavor.pink.hex, `TB: ${hoveredNode != null ? (<Node> hoveredNode).toolbox : "n/a"} | TP: ${hoveredNode != null ? (<Node> hoveredNode).template : "n/a"}`]
    ]

    for (let i = 0; i < debugLines.length; i++) {
        let [color, line] = debugLines[i];
        fillColor(color);
        ctx.fillText(line, canvas.width - 4, 4 + (i * 18))
    }

    updateBackground()
}

function drawOrExit() {
    try {
        draw()
        requestAnimationFrame(drawOrExit)
    } catch (e) {
        showError(e)
    }
}

export function initRenderer() {
    // Scale the canvas to the entire size of the window
    initCanvas();
    window.addEventListener("resize", () => initCanvas());

    // Keep track of mouse state
    canvas.addEventListener("mousemove", (event) => {
        canvasMouseX = event.clientX;
        canvasMouseY = event.clientY;

        workMouseX = canvasMouseX - script.camera[0]
        workMouseY = canvasMouseY - script.camera[1]
    });

    // Add events to canvas
    initEditor(canvas);

    // Generate default nodes for the toolbox
    initToolbox()

    // Start draw loop
    requestAnimationFrame(drawOrExit);
}