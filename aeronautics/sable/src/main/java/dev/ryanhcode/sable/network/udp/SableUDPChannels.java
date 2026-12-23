package dev.ryanhcode.sable.network.udp;

import io.netty.channel.Channel;
import io.netty.channel.epoll.EpollDatagramChannel;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.kqueue.KQueueDatagramChannel;
import io.netty.channel.kqueue.KQueueSocketChannel;
import io.netty.channel.socket.nio.NioDatagramChannel;
import net.minecraft.server.network.EventLoopGroupHolder;

/**
 * Picks the datagram channel that runs on the same transport as a vanilla event loop group.
 */
public final class SableUDPChannels {
    private SableUDPChannels() {
    }

    public static Class<? extends Channel> datagramChannel(final EventLoopGroupHolder holder) {
        if (holder.channelCls() == EpollSocketChannel.class) {
            return EpollDatagramChannel.class;
        }
        if (holder.channelCls() == KQueueSocketChannel.class) {
            return KQueueDatagramChannel.class;
        }
        return NioDatagramChannel.class;
    }
}
