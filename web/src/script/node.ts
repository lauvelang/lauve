import {Id, Rectangle} from "../utils";
import {Definition, lookupDefinition, MISSINGNO, Part} from "./definitions";
import {Script} from "./script";
import {script} from "../editor/state";

export class Argument {
    resolved: boolean;
    value: string | any;

    oldResolvedValue: any = null;

    constructor(resolved: boolean, value: any | string) {
        this.resolved = resolved;
        this.value = value;
    }
}

const NODE_ID_LENGTH = 12;
const NODE_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-=_+()*&^%$#@!,.<>?/;:";
export function generateNodeId() {
    let result = '';
    for (let i = 0; i < NODE_ID_LENGTH; i++) {
        result += NODE_CHARSET.charAt(Math.floor(Math.random() * NODE_CHARSET.length));
    }
    return result;
}

export function findLastInStack(root: Node): Node {
    let current = root;
    while (current.next) {
        current = script.lookupNode(current.next)!;
    }
    return current;
}

export function findFirstInStack(root: Node): Node {
    let current = root;
    while (current.parent) { current = script.lookupNode(current.parent)!; }
    return current;
}

export const SUBSTACK_PREFIX = "substack";
export function getSubstackArg(n: number): string {
    return SUBSTACK_PREFIX + n;
}

export class Node {
    id: string; // Unique ID to each node
    opcode: Id; // The type of block this is
    args: Map<string, Argument>; // Any fields this node has
    parent: string | null; // Either the node above or the node that contains (if shape is input) this node
    next: string | null; // The node below this node

    renderBB: Rectangle;
    titleBB: Rectangle;

    lastModified: number;
    toolbox: boolean;
    template: boolean;

    definition: Definition;
    templates: Map<Part, Node>;

    constructor(id: string, opcode: Id, args: Map<string, Argument>, parent: string | null, next: string | null, x: number, y: number, toolbox: boolean = false, template: boolean = false) {
        this.id = id;
        this.opcode = opcode;
        this.args = args;
        this.parent = parent;
        this.next = next;

        this.renderBB = new Rectangle(x, y, 0, 0);
        this.titleBB = new Rectangle(x, y, 0, 0);

        this.lastModified = 0; this.markModified();
        this.toolbox = toolbox;
        this.template = template;

        this.definition = lookupDefinition(this.opcode);
        this.templates = this.generateTemplateMap();
    }

    generateTemplateMap(): Map<Part, Node> {
        let cache = new Map();

        for (let part of this.definition.description) {
            if (part.type !== "template") continue;

            cache.set(part, Node.templateFor(part, this.toolbox));
        }

        return cache;
    }

    getTemplate(part: Part): Node {
        return this.templates.get(part)!;
    }

    mayHaveSubstacks(): boolean {
        return this.definition.substacks > 0;
    }

    getSubstack(script: Script, n: number): Node | undefined {
        let cid = this.args.get(getSubstackArg(n))?.value;
        return script.lookupNode(cid);
    }

    getSubstackIndex(script: Script, node: Node) {
        for (let n = 0; n < this.definition.substacks; n++) {
            let stack = this.getSubstack(script, n);
            if (stack === node) return n;
        }
        return -1;
    }

    setSubstack(node: Node | null, n: number) {
        let arg = this.args.get(getSubstackArg(n));
        if (!arg) return;

        arg.value = node ? node.id : null;
    }

    linkNext(next: Node) {
        this.next = next.id;
        next.parent = this.id;
    }

    isPartOfSelf(node: Node): boolean {
        for (let arg of this.args.values()) {
            if (!arg.resolved) {
                if (node.id === arg.value) {
                    return true;
                }

                let argNode = script.lookupNode(arg.value);
                if (argNode && argNode.isPartOfSelf(node)) return true;
            }
        }
        return false;
    }

    markModified() {
        this.lastModified = Date.now();
    }

    erase() {
        for (let arg of this.args.values()) {
            if (!arg.resolved) {
                let argNode = script.lookupNode(arg.value);
                argNode?.erase()
            }
        }

        let next = script.lookupNode(this.next);
        next?.erase();

        script.removeNode(this);
    }

    // Turn into object that only contains needed data
    serialize() {
        let args: any = {}
        this.args.forEach((value, key) => {
            args[key] = [value.resolved, value.value];
        });

        let obj: any = {
            opcode: this.opcode.toString(),
            args: args,
            parent: this.parent,
            next: this.next
        }

        if (!this.parent) {
            obj.x = this.renderBB.x;
            obj.y = this.renderBB.y;
        }

        return obj;
    }

    static fromJson(id: string, data: any): Node {
        let parsedId = Id.fromString(data.opcode);
        let args = new Map<string, Argument>();
        for (const field in data.args) {
            let [resolved, value] = data.args[field];
            args.set(field, new Argument(resolved, value));
        }

        return new Node(id, parsedId, args, data.parent, data.next, data.x ?? 0, data.y ?? 0);
    }

    static defaultOf(opcode: Id, toolbox: boolean = false): Node {
        let definition: Definition = lookupDefinition(opcode);
        if (!definition) throw new Error(`Unknown opcode: ${opcode}`);

        let args = new Map<string, Argument>();
        for (const part of definition.description) {
            if (part.type !== "input" && part.type !== "option") continue;

            let arg = new Argument(true, part.type === "option" ? part.options[0] : part.sample ?? null);
            args.set(part.id, arg);
        }

        for (let i = 0; i < definition.substacks; i++) {
            args.set(getSubstackArg(i), new Argument(true, null));
        }

        let id = toolbox ? opcode.toString() : generateNodeId();
        return new Node(id, opcode, args, null, null, 0, 0, toolbox, toolbox);
    }

    static shallowCopy(node: Node): Node {
        let copiedArgs = new Map<string, Argument>();
        for (let [key, value] of node.args) {
            copiedArgs.set(key, new Argument(true, value.value))
        }

        return new Node(generateNodeId(), node.opcode, copiedArgs, null, null, 0, 0, false, false)
    }

    static templateFor(part: Part, toolbox: boolean): Node {
        if (part.type !== "template") throw new Error(`Part must be a template`);

        let definition: Definition = lookupDefinition(Id.fromString(part.opcode));
        if (!definition) throw new Error(`Unknown opcode: ${part.opcode}`);

        let args = new Map<string, Argument>();
        for (const key of Object.keys(part.args)) {
            args.set(key, new Argument(true, part.args[key]));
        }

        return new Node(part.id, Id.fromString(part.opcode), args, null, null, 0, 0, toolbox, true);
    }
}