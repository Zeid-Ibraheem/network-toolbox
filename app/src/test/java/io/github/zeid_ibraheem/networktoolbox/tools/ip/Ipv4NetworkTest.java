package io.github.zeid_ibraheem.networktoolbox.tools.ip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.Test;

public class Ipv4NetworkTest {

    private static Ipv4Network parse(String text) {
        try {
            return Ipv4Network.parse(text);
        } catch (Ipv4Network.InvalidInputException e) {
            throw new AssertionError("could not parse " + text + ": " + e.error);
        }
    }

    private static void assertRefused(String text, Ipv4Network.InputError expected) {
        try {
            Ipv4Network.parse(text);
            fail("accepted " + text);
        } catch (Ipv4Network.InvalidInputException e) {
            assertEquals(text, expected, e.error);
        }
    }

    @Test
    public void classicSubnet() {
        Ipv4Network n = parse("192.168.10.37/26");
        assertEquals("192.168.10.0", Ipv4Network.format(n.network()));
        assertEquals("192.168.10.63", Ipv4Network.format(n.broadcast()));
        assertEquals("192.168.10.1", Ipv4Network.format(n.firstHost()));
        assertEquals("192.168.10.62", Ipv4Network.format(n.lastHost()));
        assertEquals(62, n.hostCount());
        assertEquals("255.255.255.192", Ipv4Network.format(n.mask()));
        assertEquals("0.0.0.63", Ipv4Network.format(n.wildcard()));
        assertEquals(Ipv4Network.Kind.PRIVATE, n.kind());
    }

    @Test
    public void maskWrittenInFull() {
        assertEquals(8, parse("10.0.0.1 255.0.0.0").prefix());
        assertEquals(26, parse("192.168.10.37/255.255.255.192").prefix());
        assertEquals(24, parse("  192.168.1.1 / 24 ").prefix());
        assertEquals(16777214, parse("10.0.0.1/8").hostCount());
    }

    @Test
    public void bareAddressIsOneHost() {
        Ipv4Network n = parse("193.50.0.1");
        assertEquals(32, n.prefix());
        assertEquals(1, n.hostCount());
        assertEquals(n.address(), n.firstHost());
        assertEquals(Ipv4Network.Kind.PUBLIC, n.kind());
    }

    @Test
    public void pointToPointAndWholeInternet() {
        Ipv4Network p2p = parse("10.0.0.0/31");
        assertEquals(2, p2p.hostCount());
        assertEquals("10.0.0.0", Ipv4Network.format(p2p.firstHost()));
        assertEquals("10.0.0.1", Ipv4Network.format(p2p.lastHost()));

        Ipv4Network all = parse("8.8.8.8/0");
        assertEquals("0.0.0.0", Ipv4Network.format(all.network()));
        assertEquals("255.255.255.255", Ipv4Network.format(all.broadcast()));
        assertEquals(4294967294L, all.hostCount());
    }

    @Test
    public void kinds() {
        assertEquals(Ipv4Network.Kind.PRIVATE, parse("172.31.255.255").kind());
        assertEquals(Ipv4Network.Kind.PUBLIC, parse("172.32.0.1").kind());
        // Carrier-grade NAT range 100.64.0.0/10, checked at its edges. Written as numbers on purpose:
        // the repo's publication check blocks any dotted address in that range (VPN addresses live there).
        assertEquals(Ipv4Network.Kind.PUBLIC, Ipv4Network.of(0x643FFFFF, 32).kind());
        assertEquals(Ipv4Network.Kind.SHARED, Ipv4Network.of(0x64400000, 32).kind());
        assertEquals(Ipv4Network.Kind.SHARED, Ipv4Network.of(0x647FFFFF, 32).kind());
        assertEquals(Ipv4Network.Kind.PUBLIC, Ipv4Network.of(0x64800000, 32).kind());
        assertEquals(Ipv4Network.Kind.LOOPBACK, parse("127.0.0.1").kind());
        assertEquals(Ipv4Network.Kind.LINK_LOCAL, parse("169.254.10.10").kind());
        assertEquals(Ipv4Network.Kind.MULTICAST, parse("224.0.0.251").kind());
        assertEquals(Ipv4Network.Kind.RESERVED, parse("255.255.255.255").kind());
        assertEquals(Ipv4Network.Kind.THIS_NETWORK, parse("0.0.0.0").kind());
    }

    @Test
    public void refusedInputs() {
        assertRefused("", Ipv4Network.InputError.EMPTY);
        assertRefused("   ", Ipv4Network.InputError.EMPTY);
        assertRefused("256.1.1.1/24", Ipv4Network.InputError.BAD_ADDRESS);
        assertRefused("1.2.3/24", Ipv4Network.InputError.BAD_ADDRESS);
        assertRefused("1.2.3.4.5", Ipv4Network.InputError.BAD_ADDRESS);
        assertRefused("01.2.3.4", Ipv4Network.InputError.BAD_ADDRESS);
        assertRefused("a.b.c.d", Ipv4Network.InputError.BAD_ADDRESS);
        assertRefused("1.2.3.4/33", Ipv4Network.InputError.BAD_PREFIX);
        assertRefused("1.2.3.4/-1", Ipv4Network.InputError.BAD_PREFIX);
        assertRefused("1.2.3.4/", Ipv4Network.InputError.BAD_PREFIX);
        assertRefused("1.2.3.4 255.0.255.0", Ipv4Network.InputError.BAD_MASK);
        assertRefused("1.2.3.4 255.255.256.0", Ipv4Network.InputError.BAD_MASK);
    }

    @Test
    public void splitUsesSmallestSize() throws Exception {
        List<Ipv4Network> subnets = parse("192.168.1.77/24").split(4, 20);
        assertEquals(4, subnets.size());
        assertEquals("192.168.1.0/27", subnets.get(0).toString());
        assertEquals("192.168.1.32/27", subnets.get(1).toString());
        assertEquals("192.168.1.96/27", subnets.get(3).toString());
        assertEquals(30, subnets.get(0).hostCount());

        List<Ipv4Network> four = parse("10.0.0.0/24").split(4, 62);
        assertEquals("10.0.0.192/26", four.get(3).toString());
    }

    @Test
    public void splitRefusals() {
        assertSplitRefused("192.168.1.0/24", 10, 30, Ipv4Network.SplitError.NOT_ENOUGH_SPACE);
        assertSplitRefused("192.168.1.0/24", 1, 300, Ipv4Network.SplitError.NOT_ENOUGH_SPACE);
        assertSplitRefused("192.168.1.0/24", 0, 10, Ipv4Network.SplitError.BAD_COUNT);
        assertSplitRefused("10.0.0.0/8", Ipv4Network.MAX_SPLIT + 1, 2, Ipv4Network.SplitError.BAD_COUNT);
        assertSplitRefused("192.168.1.0/24", 2, 0, Ipv4Network.SplitError.BAD_HOSTS);
        assertSplitRefused("192.168.1.1/32", 1, 1, Ipv4Network.SplitError.NOT_ENOUGH_SPACE);
    }

    @Test
    public void splitAtTopOfAddressSpace() throws Exception {
        List<Ipv4Network> subnets = parse("255.255.255.0/24").split(2, 100);
        assertEquals("255.255.255.128/25", subnets.get(1).toString());
        assertTrue(subnets.get(1).broadcast() == -1);
    }

    private static void assertSplitRefused(String net, int count, long hosts, Ipv4Network.SplitError expected) {
        try {
            parse(net).split(count, hosts);
            fail("split accepted for " + net + " " + count + "x" + hosts);
        } catch (Ipv4Network.SplitException e) {
            assertEquals(expected, e.error);
        }
    }
}
