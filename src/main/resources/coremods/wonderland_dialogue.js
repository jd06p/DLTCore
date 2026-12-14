function initializeCoreMod() {
    var asm = Java.type('net.minecraftforge.coremod.api.ASMAPI');
    var op = Java.type('org.objectweb.asm.Opcodes');
    var Type = Java.type('org.objectweb.asm.Type');
    var Insn = Java.type('org.objectweb.asm.tree.InsnNode');
    var Var = Java.type('org.objectweb.asm.tree.VarInsnNode');
    var Call = Java.type('org.objectweb.asm.tree.MethodInsnNode');
    var Label = Java.type('org.objectweb.asm.tree.LabelNode');
    var Catch = Java.type('org.objectweb.asm.tree.TryCatchBlockNode');
    var Ldc = Java.type('org.objectweb.asm.tree.LdcInsnNode');
    var List = Java.type('org.objectweb.asm.tree.InsnList');
    var index = asm.loadData('wonderland-dialogue-index.json');
    var bridge = 'com/jonathan/chatoverhaul/event/WonderlandDialogue';
    var targets = {};
    var dialogue = {};
    for (var i = 0; i < index.targets.length; i++) {
        targets[index.targets[i].replace(/\./g, '/')] = true;
    }
    for (var i = 0; i < index.dialogue.length; i++) dialogue[index.dialogue[i]] = true;
    var playerList = 'net/minecraft/server/players/PlayerList';
    var broadcast = asm.mapMethod('m_240416_');
    var spawn = asm.mapMethod('m_262496_');
    var entity = 'Lnet/minecraft/world/entity/Entity;';
    var world = 'Lnet/minecraft/world/level/LevelAccessor;';

    function helper(name, desc) {
        return new Call(op.INVOKESTATIC, bridge, name, desc, false);
    }

    function scope(node, method, original) {
        var entitySlot = -1, worldSlot = -1, coords = -1;
        var slot = (method.access & op.ACC_STATIC) !== 0 ? 0 : 1;
        if (slot === 1 && /^net\/mcreator\/thewonderland\/entity\/[^/$]+Entity$/.test(node.name)) entitySlot = 0;
        var args = Type.getArgumentTypes(method.desc);
        for (var i = 0; i < args.length; i++) {
            var desc = String(args[i].getDescriptor());
            if (entitySlot < 0 && (desc === entity || desc === 'Lnet/minecraft/world/entity/LivingEntity;'
                || desc === 'Lnet/minecraft/world/entity/player/Player;'
                || desc === 'Lnet/minecraft/server/level/ServerPlayer;')) entitySlot = slot;
            if (desc === world && i + 3 < args.length && args[i + 1].getSort() === Type.DOUBLE
                && args[i + 2].getSort() === Type.DOUBLE && args[i + 3].getSort() === Type.DOUBLE) {
                worldSlot = slot;
                coords = slot + 1;
            }
            slot += args[i].getSize();
        }
        if (entitySlot < 0 && worldSlot < 0) return;

        var token = method.maxLocals++;
        var start = new Label(), end = new Label(), handler = new Label();
        var entry = new List();
        entry.add(entitySlot < 0 ? new Insn(op.ACONST_NULL) : new Var(op.ALOAD, entitySlot));
        entry.add(worldSlot < 0 ? new Insn(op.ACONST_NULL) : new Var(op.ALOAD, worldSlot));
        for (var axis = 0; axis < 3; axis++) {
            entry.add(coords < 0 ? new Insn(op.DCONST_0) : new Var(op.DLOAD, coords + axis * 2));
        }
        entry.add(new Ldc(node.name.substring(node.name.lastIndexOf('/') + 1)));
        entry.add(helper('open', '(' + entity + world + 'DDDLjava/lang/String;)Ljava/lang/Object;'));
        entry.add(new Var(op.ASTORE, token));
        entry.add(start);
        method.instructions.insert(entry);
        for (var i = 0; i < original.length; i++) {
            var code = original[i].getOpcode();
            if (code < op.IRETURN || code > op.RETURN) continue;
            var exit = new List();
            exit.add(new Var(op.ALOAD, token));
            exit.add(helper('close', '(Ljava/lang/Object;)V'));
            method.instructions.insertBefore(original[i], exit);
        }
        method.instructions.add(end);
        method.instructions.add(handler);
        method.instructions.add(new Var(op.ALOAD, token));
        method.instructions.add(helper('close', '(Ljava/lang/Object;)V'));
        method.instructions.add(new Insn(op.ATHROW));
        method.tryCatchBlocks.add(new Catch(start, end, handler, null));
        method.maxStack += 9;
    }

    return {
        wonderlandDialogue: {
            target: { type: 'CLASS', names: function () { return index.targets; } },
            transformer: function (node) {
                // No One also speaks through queued player reactions and a separate speech entity.
                // Fix its literal sender before Component construction, preserving the styled body.
                var noOne = dialogue[node.name] && /^net\/mcreator\/thewonderland\/procedures\/NoOne(Chat|PossessedSpawn|Spawn|SpeechSpawn|SpeechTick)Procedure$/.test(node.name);
                for (var m = 0; m < node.methods.size(); m++) {
                    var method = node.methods.get(m);
                    if (method.name === '<init>' || method.name === '<clinit>') continue;
                    var original = method.instructions.toArray();
                    var context = false;
                    for (var i = 0; i < original.length; i++) {
                        var call = original[i];
                        if (noOne && call instanceof Ldc && /^< >( |$)/.test(String(call.cst))) {
                            call.cst = String(call.cst).replace(/^< >/, '<\u273A>');
                        }
                        if (!(call instanceof Call)) continue;
                        if (call.owner === playerList && (call.name === broadcast || call.name === 'm_240416_')
                            && call.desc === '(Lnet/minecraft/network/chat/Component;Z)V' && dialogue[node.name]) {
                            method.instructions.set(call, helper('deliver',
                                '(L' + playerList + ';Lnet/minecraft/network/chat/Component;Z)V'));
                            context = true;
                        } else if (call.owner === 'net/mcreator/thewonderland/TheWonderlandMod'
                            && call.name === 'queueServerWork' && call.desc === '(ILjava/lang/Runnable;)V') {
                            method.instructions.insertBefore(call, helper('capture', '(Ljava/lang/Runnable;)Ljava/lang/Runnable;'));
                            context = true;
                        } else if (call.owner === 'net/minecraft/world/entity/EntityType'
                            && (call.name === spawn || call.name === 'm_262496_') && call.desc.endsWith(entity)
                            && dialogue[node.name]) {
                            var capture = new List();
                            capture.add(new Insn(op.DUP));
                            capture.add(helper('spawned', '(' + entity + ')V'));
                            method.instructions.insert(call, capture);
                            method.maxStack += 1;
                        } else if (targets[call.owner]) {
                            context = true;
                        }
                    }
                    if (context) scope(node, method, method.instructions.toArray());
                }
                return node;
            }
        }
    };
}
