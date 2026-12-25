// One-shot source migration helper. Inputs are official Yarn/intermediary and
// Mojang 1.19.2 mappings, downloaded separately; no mappings are redistributed.
// Outputs a new source tree and never overwrites the legacy source trees.
import fs from 'node:fs';
import path from 'node:path';

const [mappingDir, destination] = process.argv.slice(2);
if (!mappingDir || !destination) throw new Error('Usage: node tools/port-yarn.mjs <mapping-dir> <new-source-dir>');
if (fs.existsSync(destination)) throw new Error('Destination already exists; refusing to overwrite a hand-ported source tree');
const read = name => fs.readFileSync(path.join(mappingDir, `mediaworks-${name}`), 'utf8');
const classes = new Map(), members = new Map();
let owner;
for (const line of read('mojmap.txt').split(/\r?\n/)) {
    if (!line || line.startsWith('#')) continue;
    if (!line.startsWith(' ')) {
        const match = line.match(/^(.*?) -> (.*?):$/);
        if (match) { owner = match[2]; classes.set(owner, match[1]); }
    } else {
        const match = line.trim().match(/^(.*?) -> (.*)$/);
        if (!match) continue;
        const name = match[1].replace(/^\d+:\d+:/, '').split(' ').at(-1).split('(')[0];
        members.set(`${owner}:${match[2]}`, name);
    }
}
const intermediaryClasses = new Map(), intermediaryMembers = new Map();
for (const line of read('intermediary.tiny').split(/\r?\n/)) {
    const p = line.split('\t');
    if (p[0] === 'c') {
        owner = p[1].replaceAll('/', '.');
        intermediaryClasses.set(p[2], classes.get(owner));
    } else if (p[1] === 'f' || p[1] === 'm') {
        intermediaryMembers.set(p[4], members.get(`${owner}:${p[3]}`));
    }
}
const replacements = new Map(), candidates = new Map();
for (const line of read('yarn.tiny').split(/\r?\n/)) {
    const p = line.split('\t');
    if (p[0] === 'c') {
        const target = intermediaryClasses.get(p[1]);
        if (target) {
            replacements.set(p[2].replaceAll('/', '.').replaceAll('$', '.'), target.replaceAll('$', '.'));
        }
    } else if (p[1] === 'f' || p[1] === 'm') {
        const target = intermediaryMembers.get(p[3]);
        if (!target || target === '<init>') continue;
        if (!candidates.has(p[4])) candidates.set(p[4], new Set());
        candidates.get(p[4]).add(target);
    }
}
const memberReplacements = new Map();
// Never guess members from simple names: obfuscated overloads can have distinct
// names and intermediary member ids alone do not encode their descriptors.
for (const [from, to] of Object.entries({
    getPos: 'position', getBlockPos: 'blockPosition', squaredDistanceTo: 'distanceToSqr',
    addStatusEffect: 'addEffect', hasStatusEffect: 'hasEffect', removeStatusEffect: 'removeEffect',
    getStatusEffect: 'getEffect', getRotationVec: 'getViewVector', getEyePos: 'getEyePosition',
    getEquippedStack: 'getItemBySlot', getMainHandStack: 'getMainHandItem',
    getOffHandStack: 'getOffhandItem', getStackInHand: 'getItemInHand',
    getInventory: 'getInventory', getSubNbt: 'getTagElement',
    getOrCreateSubNbt: 'getOrCreateTagElement', setSubNbt: 'addTagElement',
    removeSubNbt: 'removeTagKey', getNbt: 'getTag', getOrCreateNbt: 'getOrCreateTag',
    setNbt: 'setTag', containsUuid: 'hasUUID', getUuid: 'getUUID', putUuid: 'putUUID',
    isOf: 'is', getRawId: 'getId', writeNbt: 'save', readNbt: 'load',
    sendMessage: 'sendSystemMessage', getEntityWorld: 'level',
    markDirty: 'setChanged', getSquaredDistance: 'distSqr',
    getYaw: 'getYRot', getPitch: 'getXRot', setYaw: 'setYRot', setPitch: 'setXRot',
    getTickDelta: 'getGameTimeDeltaPartialTick', getVelocity: 'getDeltaMovement',
    setVelocity: 'setDeltaMovement', getRotationClient: 'getYRot',
    isCreative: 'isCreative', getDisplayName: 'getDisplayName'
})) memberReplacements.set(from, to);
const hexClasses = new Map();
for (const entry of read('hexclasses.txt').split(/\r?\n/)) {
    if (!entry.endsWith('.class') || entry.includes('$')) continue;
    const fullName = entry.slice(0, -6).replaceAll('/', '.').replace(/^\uFEFF/, '');
    hexClasses.set(fullName.split('.').at(-1), fullName);
}
// API changes that are simple renames (structural migrations remain manual).
for (const [from, to] of Object.entries({
    'net.minecraft.util.registry.Registry': 'net.minecraft.core.Registry',
    'net.minecraft.util.registry.RegistryKey': 'net.minecraft.resources.ResourceKey',
    'at.petrak.hexcasting.api.spell.casting.CastingContext': 'at.petrak.hexcasting.api.casting.eval.CastingEnvironment',
    CastingContext: 'CastingEnvironment',
    'at.petrak.hexcasting.api.spell.casting.CastingHarness': 'at.petrak.hexcasting.api.casting.eval.vm.CastingVM',
    CastingHarness: 'CastingVM',
    FrozenColorizer: 'FrozenPigment',
    'dev.architectury.registry.registries.Registries': 'dev.architectury.registry.registries.RegistrarManager',
    Registries: 'RegistrarManager',
    'net.fabricmc.api.EnvType': 'net.neoforged.api.distmarker.Dist',
    'net.fabricmc.api.Environment': 'net.neoforged.api.distmarker.OnlyIn',
    EnvType: 'Dist', Environment: 'OnlyIn', CLIENT: 'CLIENT'
})) replacements.set(from, to);
const escape = s => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
function transform(source) {
    const local = new Map(replacements);
    for (const match of source.matchAll(/^import (net\.minecraft\.[\w.]+);?$/gm)) {
        const mapped = replacements.get(match[1]);
        if (mapped) local.set(match[1].split('.').at(-1), mapped.split('.').at(-1));
    }
    const pattern = new RegExp('(?<![\\w$])(?:' + [...local.keys()].sort((a,b) => b.length-a.length).map(escape).join('|') + ')(?![\\w$])', 'g');
    return source.split('\n').map(line => {
        if (/^import at\.petrak\.hexcasting\./.test(line)) {
            line = line.replace(/at\.petrak\.hexcasting\.[\w.]+/g, name => {
                const simple = name.split('.').at(-1);
                if (simple === 'CastingContext') return 'at.petrak.hexcasting.api.casting.eval.CastingEnvironment';
                if (simple === 'CastingHarness') return 'at.petrak.hexcasting.api.casting.eval.vm.CastingVM';
                if (simple === 'FrozenColorizer') return 'at.petrak.hexcasting.api.pigment.FrozenPigment';
                return hexClasses.get(simple) ?? name.replace('.api.spell.', '.api.casting.');
            });
        }
        line = line.replace(pattern, match => local.get(match));
        if (/^\s*(package|import)\b/.test(line)) return line;
        return line.replace(/(?<=\.)[A-Za-z_$][\w$]*(?=\s*\()/g, name => memberReplacements.get(name) ?? name)
            .replace(/\b[A-Z][A-Z_0-9]+\b/g, name => memberReplacements.get(name) ?? name);
    }).join('\n');
}
function migrate(dir) {
    for (const entry of fs.readdirSync(dir, {withFileTypes: true})) {
        const file = path.join(dir, entry.name);
        if (entry.isDirectory()) migrate(file);
        else if (/\.(java|kt)$/.test(file)) {
            const relative = file.split(/src[\\/]main[\\/]java[\\/]/)[1];
            const output = path.join(destination, relative);
            fs.mkdirSync(path.dirname(output), {recursive:true});
            let migrated = transform(fs.readFileSync(file, 'utf8'));
            if (file.endsWith('.kt')) migrated = migrated.replace(/\.is\(/g, '.`is`(');
            fs.writeFileSync(output, migrated);
        }
    }
}
migrate('common/src/main/java');
console.log(`Migrated common sources to ${destination}; review all API changes before compiling.`);
