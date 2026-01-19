package io.netroaki.dungeonplay.api.packet;

import io.netty.buffer.ByteBuf;

/**
 * Base class for client-bound game packets
 */
public abstract class ClientGamePacket {
    public abstract void handle();
    
    public abstract String getId();
    
    public abstract ByteBuf toBytes();
    
    public abstract void fromBytes(ByteBuf buf);
}

