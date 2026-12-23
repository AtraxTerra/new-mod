#!/usr/bin/env python3
"""Applies mechanical 1.21.1 -> 26.2 fixes at the positions javac complains about.

usage: fix_by_error.py javac.log
Every rule is (message regex, source regex, replacement, imports). The source regex is matched as close as possible to
the reported column, so the same method name on unrelated types is left alone.
"""
import re
import sys

CP = 'dev.ryanhcode.sable.compat.'
EFFECTS = {'MOVEMENT_SPEED': 'SPEED', 'MOVEMENT_SLOWDOWN': 'SLOWNESS', 'DAMAGE_BOOST': 'STRENGTH', 'HEAL': 'INSTANT_HEALTH',
           'HARM': 'INSTANT_DAMAGE', 'DIG_SPEED': 'HASTE', 'DIG_SLOWDOWN': 'MINING_FATIGUE', 'DAMAGE_RESISTANCE': 'RESISTANCE',
           'CONFUSION': 'NAUSEA', 'JUMP': 'JUMP_BOOST'}
CALL = r'(?:[\w.]+|\((?:[^()]|\([^()]*\))*\))+'  # simple receiver expression
ARG = r'((?:[^(),]|\((?:[^()]|\((?:[^()]|\([^()]*\))*\))*\))+)'
RULES = [
    (r'constructor ChunkPos.*found:\s*long', r'new ChunkPos\(', 'ChunkPos.unpack(', ()),
    (r'method asLong\(int,int\)> @(class )?ChunkPos', r'ChunkPos\.asLong\(', 'ChunkPos.pack(', ()),
    (r'method getMinSection\(\)', r'\.getMinSection\(\)', '.getMinSectionY()', ()),
    (r'method getMaxSection\(\)', r'\.getMaxSection\(\)', '.getMaxSectionY() + 1', ()),
    (r'method getCenter\(\)> @(class )?(Mutable)?BlockPos', r'((?:this\.)?\w+(?:\.\w+)*(?:\((?:[^()]|\([^()]*\))*\))?)\.getCenter\(\)', r'Vec3.atCenterOf(\1)', ('net.minecraft.world.phys.Vec3',)),
    (r'method is\(TagKey<EntityType<\?>>\)', r'\.is\(', '.builtInRegistryHolder().is(', ()),
    (r'method moveTo\(Vec3\)', r'\.moveTo\(', '.snapTo(', ()),
    (r'method getNormal\(\)', r'\.getNormal\(\)', '.getUnitVec3i()', ()),
    (r'variable SECTION_SIZE', r'LevelChunkSection\.SECTION_SIZE', '4096', ()),
    (r'method createUUID\(UUID\)', r'NbtUtils\.createUUID\(' + ARG + r'\)', r'new IntArrayTag(UUIDUtil.uuidToIntArray(\1))', ('net.minecraft.nbt.IntArrayTag', 'net.minecraft.core.UUIDUtil')),
    (r'method loadUUID\(Tag\)', r'NbtUtils\.loadUUID\(' + ARG + r'\)', r'UUIDUtil.uuidFromIntArray(\1.asIntArray().orElseThrow())', ('net.minecraft.core.UUIDUtil',)),
    (r'getNearest\((double,double,double|int,int,int)\)', r'Direction\.getNearest\(', 'Direction.getApproximateNearest(', ()),
    (r'method getPosition\(\)> @(class )?Camera', r'\.getPosition\(\)', '.position()', ()),
    (r'method getMainCamera\(\)', r'\.getMainCamera\(\)', '.mainCamera()', ()),
    (r'non-static method getLoadingModList', r'FMLLoader\.getLoading', 'FMLLoader.getCurrent().getLoading', ()),
    (r'random has protected access', r'\.random\b', '.getRandom()', ()),
    (r'method location\(\)> @(class )?ResourceKey', r'\.location\(\)', '.identifier()', ()),
    (r'method reference.*location\(\)', r'::location\b', '::identifier', ()),
    (r'method getLocation\(\)> @(class )?SoundEvent', r'\.getLocation\(\)', '.location()', ()),
    (r'method getId\(\)> @(class )?GameProfile', r'\.getId\(\)', '.id()', ()),
    (r'method getName\(\)> @(class )?GameProfile', r'\.getName\(\)', '.name()', ()),
    (r'method getProperties\(\)> @(class )?GameProfile', r'\.getProperties\(\)', '.properties()', ()),
    (r'variable \w+> @class MobEffects', r'MobEffects\.(\w+)', lambda m: 'MobEffects.' + EFFECTS.get(m[1], m[1]), ()),
    (r'method asLong\((int,int|BlockPos)\)> @(class )?ChunkPos', r'\.asLong\(', '.pack(', ()),
    (r'method reference.*asLong', r'ChunkPos::asLong\b', 'ChunkPos::pack', ()),
    (r'method toLong\(\)> @(class )?ChunkPos', r'\.toLong\(\)', '.pack()', ()),
    (r'\bx has private access in ChunkPos', r'\.x\b(?!\()', '.x()', ()),
    (r'\bz has private access in ChunkPos', r'\.z\b(?!\()', '.z()', ()),
    (r'constructor ChunkPos in record', r'new ChunkPos\(', 'ChunkPos.containing(', ()),
    (r'noCollission', r'\.noCollission\(', '.noCollision(', ()),
    (r'method getUUID\(String\)> @(class )?CompoundTag', r'\.getUUID\(' + ARG + r'\)', r'.read(\1, UUIDUtil.CODEC).orElseThrow()', ('net.minecraft.core.UUIDUtil',)),
    (r'method hasUUID\(String\)> @(class )?CompoundTag', r'\.hasUUID\(' + ARG + r'\)', r'.read(\1, UUIDUtil.CODEC).isPresent()', ('net.minecraft.core.UUIDUtil',)),
    (r'method putUUID\(String,UUID\)> @(class )?CompoundTag', r'\.putUUID\(' + ARG + ',' + ARG + r'\)', r'.store(\1, UUIDUtil.CODEC,\2)', ('net.minecraft.core.UUIDUtil',)),
    (r'incompatible types: Optional<Reference<', r'\.get\(', '.getValue(', ()),
    (r'@Optional<Reference<', r'\.get\(', '.getValue(', ()),
    (r'method getDescriptionId\(\)> @(class )?ItemStack', r'\.getDescriptionId\(\)', '.getItem().getDescriptionId()', ()),
    (r'no suitable method found for create\((Level|ServerLevel|ClientLevel)\)', r'\.create\(' + ARG + r'\)', r'.create(\1, EntitySpawnReason.MOB_SUMMONED)', ('net.minecraft.world.entity.EntitySpawnReason',)),
    (r'Provider cannot be converted to ValueOutput', r'(this\.)?saveWithId\((\w+)\)', r'TagIO.collect(\2, this::saveWithId)', (CP + 'TagIO',)),
    (r'method hasPermission\(int\)> @(class )?CommandSourceStack', r'(\w+(?:\.\w+\(\))*)\.hasPermission\(', r'PermissionLevels.has(\1, ', (CP + 'PermissionLevels',)),
    (r'method hasPermissions\((int|Integer)\)', r'(\w+(?:\.\w+\(\))*)\.hasPermissions\(', r'PermissionLevels.has(\1, ', (CP + 'PermissionLevels',)),
    (r'method setUnsaved\(boolean\)', r'\.setUnsaved\(true\)', '.markUnsaved()', ()),
    (r'method isLit\(\)> @(class )?\w*FurnaceBlockEntity', r'(\w+)\.isLit\(\)', r'(\1.litTimeRemaining > 0)', ()),
    (r'Level cannot be converted to ServerLevel', r'\.serverTick\((\w+),', r'.serverTick((ServerLevel) \1,', ('net.minecraft.server.level.ServerLevel',)),
    (r'method exists\(String\)> @class I18n', r'I18n\.exists\(', 'Language.getInstance().has(', ('net.minecraft.locale.Language',)),
    (r'method getTags\(\)> @(class )?ItemStack', r'\.getTags\(\)', '.tags()', ()),
    (r'variable FLAT_CODEC> @class SizedIngredient', r'\.FLAT_CODEC', '.NESTED_CODEC', ()),
    (r'method serverLevel\(\)', r'\.serverLevel\(\)', '.level()', ()),
    (r'ClickEvent is abstract', r'new ClickEvent\(ClickEvent\.Action\.OPEN_URL,\s*(.*?"|\w+)\)', r'new ClickEvent.OpenUrl(java.net.URI.create(\1))', ()),
    (r'ClickEvent is abstract', r'new ClickEvent\(ClickEvent\.Action\.RUN_COMMAND,\s*', 'new ClickEvent.RunCommand(', ()),
    (r'ClickEvent is abstract', r'new ClickEvent\(ClickEvent\.Action\.SUGGEST_COMMAND,\s*', 'new ClickEvent.SuggestCommand(', ()),
    (r'ClickEvent is abstract', r'new ClickEvent\(ClickEvent\.Action\.COPY_TO_CLIPBOARD,\s*', 'new ClickEvent.CopyToClipboard(', ()),
    (r'HoverEvent is abstract', r'new HoverEvent\(HoverEvent\.Action\.SHOW_TEXT,\s*', 'new HoverEvent.ShowText(', ()),
    (r'variable CODEC_NONEMPTY', r'\.CODEC_NONEMPTY', '.CODEC', ()),
    (r'method getFoodProperties\(<null>\)', r'\.getFoodProperties\(null\)', '.get(DataComponents.FOOD)', ('net.minecraft.core.component.DataComponents',)),
    (r'method getFoodProperties\(ItemStack,<null>\)', r'(\w+)\.getItem\(\)\.getFoodProperties\(\1, null\)', r'\1.get(DataComponents.FOOD)', ('net.minecraft.core.component.DataComponents',)),
    (r'method getItems\(\)> @(class )?(Sized)?Ingredient', r'((?:\w|\.|\((?:[^()]|\([^()]*\))*\))+)\.getItems\(\)', r'Ingredients.items(\1)', (CP + 'Ingredients',)),
    (r'LEASH_KNOT_BREAK', r'LEASH_KNOT_BREAK', 'LEAD_BREAK', ()),
    (r'LEASH_KNOT_PLACE', r'LEASH_KNOT_PLACE', 'LEAD_TIED', ()),
    (r'method clearRestriction', r'\.clearRestriction\(', '.clearHome(', ()),
    (r'method restrictTo', r'\.restrictTo\(', '.setHomeTo(', ()),
    (r'method getRestrictCenter', r'\.getRestrictCenter\(', '.getHomePosition(', ()),
    (r'method moveTo\(', r'\.moveTo\(', '.snapTo(', ()),
    (r'method absMoveTo\(', r'\.absMoveTo\(', '.absSnapTo(', ()),
    (r'method getDayTime\(\)> @(class )?\w*Level', r'\.getDayTime\(\)', '.getOverworldClockTime()', ()),
    (r'class WaterlilyBlock', r'\bWaterlilyBlock\b', 'LilyPadBlock', ('net.minecraft.world.level.block.LilyPadBlock',)),
    (r'server has private access in ServerPlayer', r'\.server\b(?!\()', '.level().getServer()', ()),
    (r'method isSolidRender in class', r'\.isSolidRender\([^()]*\)', '.isSolidRender()', ()),
    (r'Component\.Serializer|Serializer> @interface Component', r'Component\.Serializer\.', 'ComponentIO.', (CP + 'ComponentIO',)),
    (r'method getParamOrNull', r'\.getParamOrNull\(', '.getOptionalParameter(', ()),
    (r'method getParam\(', r'\.getParam\(', '.getParameter(', ()),
    (r'method hasParam\(', r'\.hasParam\(', '.hasParameter(', ()),
    (r'method getNormal\(\)> @(class )?Direction', r'\.getNormal\(\)', '.getUnitVec3i()', ()),
    (r'addCooldown\(\w+,int\)', r'\.addCooldown\(this,', '.addCooldown(new ItemStack(this),', ('net.minecraft.world.item.ItemStack',)),
    (r'Reference<SoundEvent> cannot be converted to SoundEvent', r'(SoundEvents\.\w+)\b(?!\.value)', r'\1.value()', ()),
    (r'method getBuffer\(RenderType\)', r'$^', '', ()),
]


def main():
    lines = [l.rstrip('\n') for l in open(sys.argv[1]) if not l.startswith('Picked')]
    todo = {}
    for i, line in enumerate(lines):
        m = re.match(r'^(/.*?\.java):(\d+): error: (.*)', line)
        if not m:
            continue
        msg, col = m[3], None
        for k in range(1, 10):
            if i + k >= len(lines) or lines[i + k].startswith('/'):
                break
            nxt = lines[i + k]
            if col is None and re.fullmatch(r'\s*\^', nxt):
                col = nxt.index('^')
            if re.match(r'\s+symbol:', nxt):
                msg += ' <' + re.sub(r'\s+', ' ', nxt.split('symbol:')[1]).strip() + '>'
            if re.match(r'\s+found:', nxt):
                msg += ' ' + nxt.strip()
            if re.match(r'\s+location:', nxt):
                msg += ' @' + re.sub(r'variable \w+ of type ', '', nxt.split('location:')[1]).strip()
        todo.setdefault(m[1], {}).setdefault(int(m[2]), set()).add((col if col is not None else 0, msg))

    done = 0
    for path, errors in todo.items():
        src = open(path).read().split('\n')
        imports = set()
        for no, errs in errors.items():
            for col, msg in sorted(errs, reverse=True):  # right to left keeps columns valid
                for pattern, token, repl, imp in RULES:
                    if not re.search(pattern, msg):
                        continue
                    text = src[no - 1]
                    hits = list(re.finditer(token, text))
                    if not hits:
                        continue
                    hit = min(hits, key=lambda h: 0 if h.start() <= col <= h.end() else min(abs(h.start() - col), abs(h.end() - col)))
                    src[no - 1] = text[:hit.start()] + (repl(hit) if callable(repl) else hit.expand(repl)) + text[hit.end():]
                    imports.update(imp)
                    done += 1
                    break
        text = '\n'.join(src)
        for name in sorted(imports):
            if f'import {name};' not in text:
                text = re.sub(r'(\nimport )', f'\nimport {name};\\1', text, count=1)
        open(path, 'w').write(text)
    print(done, 'fixes in', len(todo), 'files')


if __name__ == '__main__':
    main()
