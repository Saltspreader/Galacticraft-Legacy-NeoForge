package micdoodle8.mods.galacticraft.core.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class VehicleMesh
{
    private final List<Vertex> vertices;

    private VehicleMesh(List<Vertex> vertices)
    {
        this.vertices = List.copyOf(vertices);
    }

    public static VehicleMesh load(ResourceManager resources, String file, String... objects)
    {
        return loadFromNamespace(resources, Constants.MOD_ID_PLANETS, file, objects);
    }

    public static VehicleMesh loadFromNamespace(ResourceManager resources, String namespace, String file, String... objects)
    {
        Identifier asset = Identifier.fromNamespaceAndPath(namespace, "models/" + file + ".obj");
        Set<String> remaining = new HashSet<>(List.of(objects));
        Set<String> selectedObjects = Set.copyOf(remaining);
        try (var reader = resources.openAsReader(asset))
        {
            List<Vector3f> positions = new ArrayList<>();
            List<Vector2f> uvs = new ArrayList<>();
            List<Vector3f> normals = new ArrayList<>();
            List<Vertex> vertices = new ArrayList<>();
            String object = "";

            String line;
            while ((line = reader.readLine()) != null)
            {
                String[] fields = line.strip().split("\\s+");
                switch (fields[0])
                {
                    case "o" -> object = fields[1];
                    case "v" -> positions.add(vector(fields));
                    case "vt" -> uvs.add(new Vector2f(Float.parseFloat(fields[1]), 1F - Float.parseFloat(fields[2])));
                    case "vn" -> normals.add(vector(fields));
                    case "f" ->
                    {
                        if (selectedObjects.contains(object))
                        {
                            if (fields.length < 4 || fields.length > 5)
                            {
                                throw new IOException("Expected triangular or quadrilateral OBJ faces");
                            }
                            List<Vertex> face = new ArrayList<>(fields.length - 1);
                            for (int i = 1; i < fields.length; i++)
                            {
                                String[] indices = fields[i].split("/", -1);
                                Vector3f position = positions.get(index(indices[0], positions.size()));
                                Vector2f uv = indices.length > 1 && !indices[1].isEmpty()
                                    ? uvs.get(index(indices[1], uvs.size())) : new Vector2f();
                                Vector3f normal = indices.length > 2 && !indices[2].isEmpty()
                                    ? normals.get(index(indices[2], normals.size())) : null;
                                face.add(new Vertex(position, uv, normal));
                            }
                            Vector3f origin = face.get(0).position;
                            Vector3f faceNormal = new Vector3f(face.get(1).position).sub(origin)
                                .cross(new Vector3f(face.get(2).position).sub(origin));
                            if (faceNormal.lengthSquared() > 0)
                            {
                                faceNormal.normalize();
                            }
                            for (Vertex vertex : face)
                            {
                                vertices.add(vertex.normal == null
                                    ? new Vertex(vertex.position, vertex.uv, faceNormal) : vertex);
                            }
                            if (fields.length == 4)
                            {
                                // Entity render types consume quads. Repeat the last vertex for a triangle.
                                vertices.add(vertices.getLast());
                            }
                            remaining.remove(object);
                        }
                    }
                    default -> { }
                }
            }
            if (vertices.isEmpty() || !remaining.isEmpty())
            {
                throw new IOException("Missing mesh faces for " + remaining);
            }
            return new VehicleMesh(vertices);
        }
        catch (IOException | RuntimeException error)
        {
            throw new IllegalStateException("Could not load vehicle model " + asset + " (" + selectedObjects + ")", error);
        }
    }

    private static Vector3f vector(String[] fields)
    {
        return new Vector3f(Float.parseFloat(fields[1]), Float.parseFloat(fields[2]), Float.parseFloat(fields[3]));
    }

    private static int index(String text, int size)
    {
        int index = Integer.parseInt(text);
        return index < 0 ? size + index : index - 1;
    }

    public void collectBounds(Consumer<Vector3fc> consumer)
    {
        Vector3f minimum = new Vector3f(this.vertices.getFirst().position);
        Vector3f maximum = new Vector3f(minimum);
        for (Vertex vertex : this.vertices)
        {
            minimum.min(vertex.position);
            maximum.max(vertex.position);
        }
        for (float x : new float[]{minimum.x, maximum.x})
        {
            for (float y : new float[]{minimum.y, maximum.y})
            {
                for (float z : new float[]{minimum.z, maximum.z})
                {
                    consumer.accept(new Vector3f(x, y, z));
                }
            }
        }
    }

    public Vector3fc[] positions()
    {
        return this.vertices.stream().map(Vertex::position).distinct().toArray(Vector3fc[]::new);
    }

    public void submit(PoseStack pose, SubmitNodeCollector collector, RenderType type, int light, int color)
    {
        this.submit(pose, collector, type, light, OverlayTexture.NO_OVERLAY, color);
    }

    public void submit(PoseStack pose, SubmitNodeCollector collector, RenderType type, int light, int overlay, int color)
    {
        collector.submitCustomGeometry(pose, type, (transform, consumer) -> {
            for (Vertex vertex : this.vertices)
            {
                consumer.addVertex(transform, vertex.position).setColor(color).setUv(vertex.uv.x, vertex.uv.y)
                        .setOverlay(overlay).setLight(light).setNormal(transform, vertex.normal);
            }
        });
    }

    private record Vertex(Vector3f position, Vector2f uv, Vector3f normal) { }
}
