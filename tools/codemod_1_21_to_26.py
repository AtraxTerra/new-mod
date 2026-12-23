#!/usr/bin/env python3
"""Mechanical 1.21.1 -> 26.2 source migration (renames, package moves, tag getters).
usage: codemod_1_21_to_26.py <minecraft-sources-dir> <java-dir>..."""
import re, sys, pathlib, collections
mc = pathlib.Path(sys.argv[1])
by_name, exist = collections.defaultdict(list), set()
for f in mc.rglob('*.java'):
    q = '.'.join(f.relative_to(mc).with_suffix('').parts)
    exist.add(q); by_name[f.stem].append(q)

# import renames where the simple name changes as well: old fqn -> new fqn
REN = {
 'net.minecraft.resources.ResourceLocation': 'net.minecraft.resources.Identifier',
 'net.minecraft.ResourceLocationException': 'net.minecraft.IdentifierException',
 'net.minecraft.client.gui.GuiGraphics': 'net.minecraft.client.gui.GuiGraphicsExtractor',
 'net.minecraft.util.Tuple': 'com.ldtteam.common.compat.Tuple',
 'net.neoforged.neoforge.common.util.INBTSerializable': 'com.ldtteam.common.compat.INBTSerializable',
 'net.minecraft.world.InteractionResultHolder': 'net.minecraft.world.InteractionResult',
 'net.minecraft.world.ItemInteractionResult': 'net.minecraft.world.InteractionResult',
 'net.minecraft.world.entity.MobSpawnType': 'net.minecraft.world.entity.EntitySpawnReason',
 'net.minecraft.util.FastColor': 'net.minecraft.util.ARGB',
 'net.minecraft.world.item.UseAnim': 'net.minecraft.world.item.ItemUseAnimation',
 'net.minecraft.world.inventory.ClickType': 'net.minecraft.world.inventory.ContainerInput',
 'net.minecraft.world.level.portal.DimensionTransition': 'net.minecraft.world.level.portal.TeleportTransition',
 'net.minecraft.world.level.block.FarmBlock': 'net.minecraft.world.level.block.FarmlandBlock',
 'net.minecraft.world.level.storage.loot.parameters.LootContextParamSet': 'net.minecraft.util.context.ContextKeySet',
 'net.minecraft.client.gui.components.PlayerFaceRenderer': 'net.minecraft.client.gui.components.PlayerFaceExtractor',
 'net.minecraft.world.item.Tier': 'net.minecraft.world.item.ToolMaterial',
 'net.minecraft.world.item.Tiers': 'net.minecraft.world.item.ToolMaterial',
 'net.neoforged.neoforge.event.AddReloadListenerEvent': 'net.neoforged.neoforge.event.AddServerReloadListenersEvent',
 'net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent': 'net.neoforged.neoforge.client.event.AddClientReloadListenersEvent',
 'net.neoforged.neoforge.client.event.RecipesUpdatedEvent': 'net.neoforged.neoforge.client.event.RecipesReceivedEvent',
 'net.minecraft.client.renderer.MultiBufferSource': 'net.minecraft.client.renderer.SubmitNodeCollector',
 'net.neoforged.neoforge.common.DeferredSpawnEggItem': 'net.minecraft.world.item.SpawnEggItem',
 'net.minecraft.client.renderer.LightTexture': 'net.minecraft.util.LightCoordsUtil',
 'net.minecraft.util.random.WeightedRandomList': 'net.minecraft.util.random.WeightedList',
}
PICK = {  # same simple name, several candidates
 'net.minecraft.client.renderer.RenderType': 'net.minecraft.client.renderer.rendertype.RenderType',
 'net.minecraft.client.resources.model.Material': 'net.minecraft.client.resources.model.sprite.Material',
 'net.minecraft.world.entity.animal.horse.Variant': 'net.minecraft.world.entity.animal.equine.Variant',
 'net.minecraft.data.tags.ItemTagsProvider': 'net.neoforged.neoforge.common.data.ItemTagsProvider',
 'net.minecraft.client.RecipeBookCategories': 'net.minecraft.world.item.crafting.RecipeBookCategories',
}
# methods/fields where the receiver type does not matter
RE = [
 (r'\.isClientSide\b(?!\s*\()', '.isClientSide()'),
 (r'\bgetMinBuildHeight\(\)', 'getMinY()'),
 (r'\bgetMaxBuildHeight\(\)', 'getMaxY() + 1'),
 (r'\bregistryOrThrow\(', 'lookupOrThrow('),
 (r'\bItemInteractionResult\.PASS_TO_DEFAULT_BLOCK_INTERACTION\b', 'InteractionResult.TRY_WITH_EMPTY_HAND'),
 (r'\bItemInteractionResult\.SKIP_DEFAULT_BLOCK_INTERACTION\b', 'InteractionResult.PASS'),
 (r'\bInteractionResultHolder\.pass\([^;]*\);', 'InteractionResult.PASS;'),
 (r'\bInteractionResultHolder\.fail\([^;]*\);', 'InteractionResult.FAIL;'),
 (r'\bInteractionResultHolder\.success\([^;]*\);', 'InteractionResult.SUCCESS;'),
 (r'\bInteractionResultHolder\.consume\([^;]*\);', 'InteractionResult.CONSUME;'),
 (r'\bnew InteractionResultHolder<>\((InteractionResult\.\w+),[^;]*\);', r'\1;'),
 (r'\bInteractionResultHolder<\w+>', 'InteractionResult'),
 (r'\bInteractionResult\.sidedSuccess\([^;]*?\);', 'InteractionResult.SUCCESS;'),
 (r'\bInteractionResult\.CONSUME_PARTIAL\b', 'InteractionResult.CONSUME'),
 (r'\bFastColor\.(?:ARGB32|ABGR32)\b', 'ARGB'),
 (r'(?<!properties\.)\bDirectionProperty\b', 'EnumProperty<Direction>'),
 (r'\bLightTexture\.FULL_BRIGHT\b', 'LightCoordsUtil.FULL_BRIGHT'),
 # tag getters are optional now
 (r'\.getCompound\(', '.getCompoundOrEmpty('),
 (r'\.getAllKeys\(\)', '.keySet()'),
 (r'\.getList\(((?:[^(),]|\([^()]*\))+),\s*[^(),]*(?:TAG_|\d)\w*(?:\.\w+)?\)', r'.getListOrEmpty(\1)'),
]
GET = {'getInt': '0', 'getLong': '0L', 'getShort': '(short) 0', 'getByte': '(byte) 0', 'getFloat': '0F', 'getDouble': '0D', 'getBoolean': 'false', 'getString': '""'}
ARG = r'((?:[^(),]|\([^()]*\))+)'
def getters(s):
    if 'net.minecraft.nbt' not in s: return s
    for g, d in GET.items():
        # receivers which are network buffers, json, configs etc. never take exactly one tag key argument
        s = re.sub(r'(?<!\bnbt)\.' + g + r'\(' + ARG + r'\)', lambda m: f'.{g}Or({m[1]}, {d})', s) if g != 'getString' else \
            re.sub(r'(\w*(?:[tT]ag|[nN][bB][tT]|[cC]ompound|OrEmpty\([^()]*\)|[dD]ata|tC|list|List)\w*)\.getString\(' + ARG + r'\)', lambda m: f'{m[1]}.getStringOr({m[2]}, "")', s)
        s = re.sub(r'\bnbt\.' + g + r'\(' + ARG + r'\)', lambda m: f'nbt.{g}Or({m[1]}, {d})', s)
    for a in ('Int', 'Byte', 'Long'):
        t = {'Int': 'int', 'Byte': 'byte', 'Long': 'long'}[a]
        s = re.sub(r'\.get' + a + r'Array\(' + ARG + r'\)(?!\s*\.or)', lambda m: f'.get{a}Array({m[1]}).orElse(new {t}[0])', s)
    # typed contains() is gone, the plain variant is close enough because getters validate the type
    return re.sub(r'\.contains\(' + ARG + r',\s*[^(),]*TAG_\w+\)', r'.contains(\1)', s)

changed, left = 0, collections.Counter()
for d in sys.argv[2:]:
    for f in sorted(pathlib.Path(d).rglob('*.java')):
        o = s = f.read_text()
        s = getters(s)
        for a, b in RE: s = re.sub(a, b, s)
        words = {}
        def imp(m):
            st, q, tail = m[1] or '', m[2], m[3] or ''
            base, member = (q, '') if not st or tail else q.rsplit('.', 1)
            if st and not tail: member = '.' + member
            for old, new in REN.items():
                if base == old or base.startswith(old + '.'):
                    words[old.rsplit('.', 1)[1]] = new.rsplit('.', 1)[1]
                    return f'import {st}{new}{base[len(old):]}{member}{tail};'
            if base == 'net.minecraft.world.level.block.state.properties.DirectionProperty':
                return 'import net.minecraft.world.level.block.state.properties.EnumProperty;\nimport net.minecraft.core.Direction;'
            parts, inner = base.split('.'), []
            while parts and '.'.join(parts) not in exist and len(parts) > 3 and parts[-2][0].isupper():
                inner.insert(0, parts.pop())
            top = '.'.join(parts)
            if top in exist or tail and not st: return m[0]
            c = [PICK[top]] if top in PICK else by_name.get(parts[-1], [])
            if len(c) == 1: return f'import {st}{".".join([c[0]] + inner)}{member}{tail};'
            left[base] += 1
            return m[0]
        s = re.sub(r'^import (static )?((?:net\.minecraft|net\.neoforged\.neoforge|com\.mojang\.(?:blaze3d|math))\.[\w.]+?)(\.\*)?;', imp, s, flags=re.M)
        for a, b in words.items():
            if a != b: s = re.sub(r'(?<![\w.])' + a + r'\b', b, s)
        # members of split registries holders
        for cls, new in (('EntityType', 'EntityTypes'), ('BlockEntityType', 'BlockEntityTypes')):
            s, n = re.subn(r'(?<![\w.])' + cls + r'\.(?=[A-Z][A-Z_]+\b)', new + '.', s)
            pkg = 'net.minecraft.world.entity.' if cls == 'EntityType' else 'net.minecraft.world.level.block.entity.'
            if n and pkg + new + ';' not in s:
                s = re.sub(r'^import ', f'import {pkg}{new};\nimport ', s, count=1, flags=re.M)
        seen, out = set(), []   # drop duplicate imports produced by merged classes
        for l in s.split('\n'):
            if l.startswith('import '):
                if l in seen: continue
                seen.add(l)
            out.append(l)
        s = '\n'.join(out)
        if s != o: f.write_text(s); changed += 1
print(changed, 'files changed; unresolved imports:')
for q, n in left.most_common(): print(' ', n, q)
