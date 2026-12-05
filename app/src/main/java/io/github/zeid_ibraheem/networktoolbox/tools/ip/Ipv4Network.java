package io.github.zeid_ibraheem.networktoolbox.tools.ip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An IPv4 address with its prefix, and everything that can be computed from it.
 * Pure Java: no Android code, so it can be tested on any computer.
 */
public final class Ipv4Network {

    /** Why a text could not be read as an address. */
    public enum InputError { EMPTY, BAD_ADDRESS, BAD_PREFIX, BAD_MASK }

    /** What kind of address this is, from the IANA special-purpose registry. */
    public enum Kind { PRIVATE, PUBLIC, LOOPBACK, LINK_LOCAL, SHARED, MULTICAST, RESERVED, THIS_NETWORK }

    /** Why a split was refused. */
    public enum SplitError { BAD_COUNT, BAD_HOSTS, NOT_ENOUGH_SPACE }

    /** Largest number of subnets a split may list, to keep the screen usable. */
    public static final int MAX_SPLIT = 256;

    public static final class InvalidInputException extends Exception {
        private static final long serialVersionUID = 1L;
        public final InputError error;

        InvalidInputException(InputError error) {
            super(error.name());
            this.error = error;
        }
    }

    public static final class SplitException extends Exception {
        private static final long serialVersionUID = 1L;
        public final SplitError error;

        SplitException(SplitError error) {
            super(error.name());
            this.error = error;
        }
    }

    private final int address;
    private final int prefix;

    private Ipv4Network(int address, int prefix) {
        this.address = address;
        this.prefix = prefix;
    }

    public static Ipv4Network of(int address, int prefix) {
        if (prefix < 0 || prefix > 32) throw new IllegalArgumentException("prefix " + prefix);
        return new Ipv4Network(address, prefix);
    }

    /**
     * Reads "192.168.10.37/26", "192.168.10.37/255.255.255.192", "192.168.10.37 255.255.255.192"
     * or a bare address (taken as /32).
     */
    public static Ipv4Network parse(String text) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) throw new InvalidInputException(InputError.EMPTY);
        String[] parts = text.trim().split("\\s*/\\s*|\\s+", -1);
        if (parts.length > 2) throw new InvalidInputException(InputError.BAD_ADDRESS);

        int address = parseAddressOrThrow(parts[0], InputError.BAD_ADDRESS);
        if (parts.length == 1) return new Ipv4Network(address, 32);

        String second = parts[1];
        if (second.contains(".")) {
            int mask = parseAddressOrThrow(second, InputError.BAD_MASK);
            int prefix = prefixOfMask(mask);
            if (prefix < 0) throw new InvalidInputException(InputError.BAD_MASK);
            return new Ipv4Network(address, prefix);
        }
        if (!second.matches("\\d{1,2}")) throw new InvalidInputException(InputError.BAD_PREFIX);
        int prefix = Integer.parseInt(second);
        if (prefix > 32) throw new InvalidInputException(InputError.BAD_PREFIX);
        return new Ipv4Network(address, prefix);
    }

    /** Reads a dotted address. Leading zeros are refused, since some tools read them as octal. */
    public static int parseAddress(String text) throws InvalidInputException {
        return parseAddressOrThrow(text, InputError.BAD_ADDRESS);
    }

    /** True if the text is a valid dotted IPv4 address. */
    public static boolean isAddress(String text) {
        try {
            parseAddress(text);
            return true;
        } catch (InvalidInputException e) {
            return false;
        }
    }

    private static int parseAddressOrThrow(String text, InputError error) throws InvalidInputException {
        if (text == null) throw new InvalidInputException(error);
        String[] octets = text.trim().split("\\.", -1);
        if (octets.length != 4) throw new InvalidInputException(error);
        int value = 0;
        for (String octet : octets) {
            if (!octet.matches("0|[1-9]\\d{0,2}")) throw new InvalidInputException(error);
            int n = Integer.parseInt(octet);
            if (n > 255) throw new InvalidInputException(error);
            value = (value << 8) | n;
        }
        return value;
    }

    /** Prefix length of a mask, or -1 if the mask's ones are not contiguous. */
    static int prefixOfMask(int mask) {
        int prefix = Integer.bitCount(mask);
        return maskOf(prefix) == mask ? prefix : -1;
    }

    static int maskOf(int prefix) {
        return prefix == 0 ? 0 : (int) (0xFFFFFFFFL << (32 - prefix));
    }

    public static String format(int ip) {
        return ((ip >>> 24) & 0xFF) + "." + ((ip >>> 16) & 0xFF) + "." + ((ip >>> 8) & 0xFF) + "." + (ip & 0xFF);
    }

    public int address() { return address; }

    public int prefix() { return prefix; }

    public int mask() { return maskOf(prefix); }

    public int wildcard() { return ~mask(); }

    public int network() { return address & mask(); }

    public int broadcast() { return network() | wildcard(); }

    /** Number of usable host addresses. /31 gives 2 (point-to-point links, RFC 3021), /32 gives 1. */
    public long hostCount() {
        if (prefix == 32) return 1;
        if (prefix == 31) return 2;
        return (1L << (32 - prefix)) - 2;
    }

    public int firstHost() {
        return prefix >= 31 ? network() : network() + 1;
    }

    public int lastHost() {
        return prefix >= 31 ? broadcast() : broadcast() - 1;
    }

    /** The network itself, e.g. 192.168.10.0/26 for 192.168.10.37/26. */
    public Ipv4Network networkOnly() {
        return new Ipv4Network(network(), prefix);
    }

    public Kind kind() {
        int a = address;
        if (in(a, 0x7F000000, 8)) return Kind.LOOPBACK;           // 127.0.0.0/8
        if (in(a, 0x0A000000, 8)) return Kind.PRIVATE;            // 10.0.0.0/8
        if (in(a, 0xAC100000, 12)) return Kind.PRIVATE;           // 172.16.0.0/12
        if (in(a, 0xC0A80000, 16)) return Kind.PRIVATE;           // 192.168.0.0/16
        if (in(a, 0x64400000, 10)) return Kind.SHARED;            // 100.64.0.0/10, carrier-grade NAT
        if (in(a, 0xA9FE0000, 16)) return Kind.LINK_LOCAL;        // 169.254.0.0/16
        if (in(a, 0xE0000000, 4)) return Kind.MULTICAST;          // 224.0.0.0/4
        if (in(a, 0xF0000000, 4)) return Kind.RESERVED;           // 240.0.0.0/4, includes broadcast
        if (in(a, 0x00000000, 8)) return Kind.THIS_NETWORK;       // 0.0.0.0/8
        return Kind.PUBLIC;
    }

    private static boolean in(int ip, int base, int bits) {
        return (ip & maskOf(bits)) == base;
    }

    /**
     * Splits this network into {@code count} equal subnets of at least {@code minHosts} usable hosts each,
     * using the smallest subnet size that fits. Starts from the network address.
     */
    public List<Ipv4Network> split(int count, long minHosts) throws SplitException {
        if (count < 1 || count > MAX_SPLIT) throw new SplitException(SplitError.BAD_COUNT);
        if (minHosts < 1) throw new SplitException(SplitError.BAD_HOSTS);

        int hostBits = 2;
        while (hostBits <= 32 && (1L << hostBits) - 2 < minHosts) hostBits++;
        int newPrefix = 32 - hostBits;
        if (newPrefix < prefix) throw new SplitException(SplitError.NOT_ENOUGH_SPACE);
        long available = 1L << (newPrefix - prefix);
        if (available < count) throw new SplitException(SplitError.NOT_ENOUGH_SPACE);

        List<Ipv4Network> subnets = new ArrayList<>(count);
        long size = 1L << hostBits;
        long start = network() & 0xFFFFFFFFL;
        for (int i = 0; i < count; i++) {
            subnets.add(new Ipv4Network((int) (start + i * size), newPrefix));
        }
        return Collections.unmodifiableList(subnets);
    }

    @Override
    public String toString() {
        return format(address) + "/" + prefix;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ipv4Network)) return false;
        Ipv4Network other = (Ipv4Network) o;
        return address == other.address && prefix == other.prefix;
    }

    @Override
    public int hashCode() {
        return 31 * address + prefix;
    }
}
