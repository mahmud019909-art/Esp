package com.example.blockesp;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelTerrainRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public class ESPRenderer {
    private static final List<BlockPos> TARGET_BLOCKS = new ArrayList<>();

    private static final RenderPipeline ESP_LINES_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blockesp", "pipeline/esp_lines"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .build()
    );

    public static void register() {
        LevelExtractionEvents.END_MAIN.register(ESPRenderer::extractBlocks);
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(ESPRenderer::renderBoxes);
    }

    private static void extractBlocks(LevelExtractionContext context) {
        TARGET_BLOCKS.clear();
        Minecraft mc = Minecraft.getInstance();
        if (!BlockESPClient.espEnabled || mc.player == null || mc.level == null) return;

        int radius = 24;
        BlockPos playerPos = mc.player.blockPosition();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    Identifier blockId = BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock());
                    if (blockId.toString().equals(BlockESPClient.selectedBlockId)) {
                        TARGET_BLOCKS.add(pos);
                    }
                }
            }
        }
    }

    private static void renderBoxes(LevelTerrainRenderContext context) {
        if (TARGET_BLOCKS.isEmpty()) return;

        Vec3 camera = context.levelState().cameraRenderState.pos;
        Matrix4f pose = new Matrix4f();

        try (ByteBufferBuilder allocator = new ByteBufferBuilder(256 * TARGET_BLOCKS.size() + 1024)) {
            BufferBuilder buffer = new BufferBuilder(allocator, VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);

            for (BlockPos pos : TARGET_BLOCKS) {
                AABB box = new AABB(pos).move(-camera.x, -camera.y, -camera.z);
                drawLineBox(buffer, pose, (float) box.minX, (float) box.minY, (float) box.minZ,
                        (float) box.maxX, (float) box.maxY, (float) box.maxZ, 0.0f, 1.0f, 0.0f, 1.0f);
            }

            MeshData mesh = buffer.build();
            if (mesh == null) return;

            GpuBuffer vertexBuffer = RenderSystem.getDevice().createBuffer(
                    () -> "BlockESP Vertex Buffer",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
                    mesh.vertexBuffer()
            );

            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.LINES);
            GpuBuffer indexBuffer = indices.getBuffer(mesh.drawState().indexCount());

            GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                    RenderSystem.getModelViewMatrix(),
                    new Vector4f(1.0f, 1.0f, 1.0f, 1.0f),
                    new Vector3f(),
                    new Matrix4f()
            );

            Minecraft mc = Minecraft.getInstance();
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();

            try (RenderPass pass = encoder.createRenderPass(
                    () -> "BlockESP Render Pass",
                    mc.getMainRenderTarget().getColorTextureView(),
                    OptionalInt.empty(),
                    mc.getMainRenderTarget().getDepthTextureView(),
                    OptionalDouble.empty()
            )) {
                pass.setPipeline(ESP_LINES_PIPELINE);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", dynamicTransforms);
                pass.setVertexBuffer(0, vertexBuffer);
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(0, 0, mesh.drawState().indexCount(), 1);
            }

            vertexBuffer.close();
            mesh.close();
        }
    }

    private static void drawLineBox(BufferBuilder buffer, Matrix4f pose,
                                    float x1, float y1, float z1, float x2, float y2, float z2,
                                    float r, float g, float b, float a) {
        // Bottom edges
        line(buffer, pose, x1, y1, z1, x2, y1, z1, r, g, b, a);
        line(buffer, pose, x2, y1, z1, x2, y1, z2, r, g, b, a);
        line(buffer, pose, x2, y1, z2, x1, y1, z2, r, g, b, a);
        line(buffer, pose, x1, y1, z2, x1, y1, z1, r, g, b, a);
        // Top edges
        line(buffer, pose, x1, y2, z1, x2, y2, z1, r, g, b, a);
        line(buffer, pose, x2, y2, z1, x2, y2, z2, r, g, b, a);
        line(buffer, pose, x2, y2, z2, x1, y2, z2, r, g, b, a);
        line(buffer, pose, x1, y2, z2, x1, y2, z1, r, g, b, a);
        // Vertical edges
        line(buffer, pose, x1, y1, z1, x1, y2, z1, r, g, b, a);
        line(buffer, pose, x2, y1, z1, x2, y2, z1, r, g, b, a);
        line(buffer, pose, x2, y1, z2, x2, y2, z2, r, g, b, a);
        line(buffer, pose, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private static void line(BufferBuilder buffer, Matrix4f pose,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float r, float g, float b, float a) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0 ? dx / len : 0;
        float ny = len > 0 ? dy / len : 1;
        float nz = len > 0 ? dz / len : 0;

        buffer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz);
        buffer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setNormal(nx, ny, nz);
    }
}
