package cc.erbse.aoc2026.lib;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Vector3DTest {

    private final Vector3D vector = new Vector3D(new Point3D(1, 2, 5), Direction3D.NEGATIVE_Z);

    @Test
    void move() {
        assertThat(vector.move()).isEqualTo(new Vector3D(new Point3D(1, 2, 4), Direction3D.NEGATIVE_Z));
        assertThat(vector.move(5).point()).isEqualTo(new Point3D(1, 2, 0));
    }

    @Test
    void oppositeKeepsPosition() {
        assertThat(vector.opposite()).isEqualTo(new Vector3D(new Point3D(1, 2, 5), Direction3D.POSITIVE_Z));
    }
}
