package com.ntmcursed.contents.machines.reactors.pwr.blocks.wreckage;

import com.hbm.main.MainRegistry;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.ntmcursed.dev.blocks.blockbase.AddonBlockBase;
import com.ntmcursed.init.Wave2PwrUiRegistrar;
import com.ntmcursed.llib.exceptions.LeafiaDevFlaw;
import com.ntmcursed.llib.group.LeafiaMap;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public abstract class PWRMeshedWreck extends AddonBlockBase implements ITileEntityProvider {

	private static final Random FALLBACK_RAND = new Random();
	private static final ThreadLocal<PWRMeshedWreckEntity> BROKEN_TE = new ThreadLocal<PWRMeshedWreckEntity>();
	public static final Map<BlockPos, TileEntity> rmCache = new LeafiaMap<BlockPos, TileEntity>();

	public PWRMeshedWreck(Material m, String s) {
		super(m, s);
		this.setHardness(5.0F);
		this.isBlockContainer = true;
	}

	public PWRMeshedWreck(Material m, SoundType sound, String s) {
		super(m, sound, s);
		this.setHardness(5.0F);
		this.isBlockContainer = true;
	}

	/**
	 * Resolves a stored block identifier across 1.12/1.7 registry naming variations
	 * (e.g. {@code "hbm:brick_concrete"} and {@code "hbm:tile.brick_concrete"}).
	 */
	public static Block resolveBlock(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		Block block = Block.getBlockFromName(name);
		if (block != null) {
			return block;
		}
		int colon = name.indexOf(':');
		if (colon > 0) {
			String domain = name.substring(0, colon);
			String path = name.substring(colon + 1);
			block = GameRegistry.findBlock(domain, path);
			if (block != null) {
				return block;
			}
			if (path.startsWith("tile.")) {
				String stripped = path.substring("tile.".length());
				block = GameRegistry.findBlock(domain, stripped);
				if (block != null) {
					return block;
				}
				return Block.getBlockFromName(domain + ":" + stripped);
			} else {
				String tiled = "tile." + path;
				block = GameRegistry.findBlock(domain, tiled);
				if (block != null) {
					return block;
				}
				return Block.getBlockFromName(domain + ":" + tiled);
			}
		}
		return null;
	}

	public static String getBlockRegistryName(Block block) {
		if (block == null) {
			return null;
		}
		Object regName = Block.blockRegistry.getNameForObject(block);
		return regName != null ? regName.toString() : null;
	}

	@Override
	public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof PWRMeshedWreckEntity) {
				PWRMeshedWreckEntity wreck = (PWRMeshedWreckEntity) te;
				if (willHarvest) {
					BROKEN_TE.set(wreck);
				}
				rmCache.put(new BlockPos(x, y, z), wreck);
			}
		}
		return super.removedByPlayer(world, player, x, y, z, willHarvest);
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
		if (!world.isRemote) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof PWRMeshedWreckEntity) {
				rmCache.put(new BlockPos(x, y, z), te);
			}
		}
		super.breakBlock(world, x, y, z, block, meta);
	}

	@Override
	public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
		try {
			super.harvestBlock(world, player, x, y, z, meta);
		} finally {
			BROKEN_TE.remove();
			rmCache.remove(new BlockPos(x, y, z));
		}
	}

	@Override
	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
		Random rand = world != null ? world.rand : FALLBACK_RAND;
		BlockPos pos = new BlockPos(x, y, z);
		TileEntity entity = BROKEN_TE.get();
		if (entity == null && world != null) {
			entity = world.getTileEntity(x, y, z);
		}
		if (entity == null) {
			entity = rmCache.remove(pos);
		}
		if (entity instanceof PWRMeshedWreckEntity) {
			PWRMeshedWreckEntity wreck = (PWRMeshedWreckEntity) entity;
			String resource = wreck.resourceLocation;
			if (resource != null && !resource.isEmpty()) {
				Item item;
				if (resource.contains("glass")) {
					item = Wave2PwrUiRegistrar.pwr_shard;
				} else {
					item = getDebrisItem();
				}
				ItemStack stack = new ItemStack(item);
				NBTTagCompound nbt = new NBTTagCompound();
				nbt.setString("block", resource);
				nbt.setInteger("meta", wreck.meta);
				stack.setTagCompound(nbt);
				for (int i = rand.nextInt(3); i < 5 + fortune; i++) {
					drops.add(stack.copy());
				}
			}
		}
		return drops;
	}

	@Override
	public void onEntityWalking(World world, int x, int y, int z, Entity entityIn) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (entity instanceof PWRMeshedWreckEntity) {
			PWRMeshedWreckEntity wreck = (PWRMeshedWreckEntity) entity;
			if (wreck.scorch > 4) {
				entityIn.setFire(4);
			}
		}
	}

	public abstract Item getDebrisItem();

	@Override
	public int getRenderType() {
		return -1;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean isBlockNormalCube() {
		return false;
	}

	@Override
	public boolean isNormalCube() {
		return false;
	}

	@Override
	public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
		return false;
	}

	public static float getHorizontalAngleForMeta(int meta) {
		switch (meta) {
			case 2: // NORTH
				return 180.0F;
			case 4: // WEST
				return 90.0F;
			case 5: // EAST
				return 270.0F;
			case 3: // SOUTH
			default:
				return 0.0F;
		}
	}

	@Override
	public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB entityBox, List list, Entity entityIn) {
		TileEntity entity = world.getTileEntity(x, y, z);
		if (entity instanceof PWRMeshedWreckEntity) {
			PWRMeshedWreckEntity wreck = (PWRMeshedWreckEntity) entity;
			Variation variation = this.getVariations().get(wreck.erosion, wreck.variation);
			if (variation == null) {
				return;
			}
			int meta = world.getBlockMetadata(x, y, z);
			for (WreckBound hitbox : variation.hitboxes) {
				WreckBound bound = hitbox.reflect();
				// Rotation algorithm parity with RenderPWRMeshedWreck
				if (meta == 0) { // DOWN
					bound = bound.rotateX(-180.0D);
				} else if (meta != 1) { // Horizontal (NORTH=2, SOUTH=3, WEST=4, EAST=5)
					bound = bound.rotateY(180.0D + getHorizontalAngleForMeta(meta)).rotateX(90.0D);
				}
				AxisAlignedBB bb = bound.compile(x, y, z);
				if (entityBox.intersectsWith(bb)) {
					list.add(bb);
				}
			}
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
		super.randomDisplayTick(world, x, y, z, rand);
		if (world.blockExists(x, y, z)) {
			TileEntity entity = world.getTileEntity(x, y, z);
			if (entity instanceof PWRMeshedWreckEntity) {
				int heat = ((PWRMeshedWreckEntity) entity).scorch;
				if (heat >= 4) {
					if (rand.nextInt(45 + 40 * (7 - heat)) == 0) {
						NBTTagCompound data = new NBTTagCompound();
						data.setString("type", "rbmkflame");
						data.setInteger("maxAge", 300);
						data.setDouble("posX", x + 0.5D);
						data.setDouble("posY", y + 1.75D + 0.75D * (heat - 4) / 3.0D);
						data.setDouble("posZ", z + 0.5D);
						MainRegistry.proxy.effectNT(data);
						world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, "fire.fire", 1.0F + rand.nextFloat(), rand.nextFloat() * 0.7F + 0.3F, false);
					}
				}
			}
		}
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new PWRMeshedWreckEntity(this);
	}

	public abstract VariationGroup getVariations();

	@Override
	public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
		int dir = BlockPistonBase.determineOrientation(world, x, y, z, placer);
		world.setBlockMetadataWithNotify(x, y, z, dir, 2);
	}

	public void create(World world, BlockPos pos, ForgeDirection face, Block sourceBlock, int sourceMeta, Erosion erosion, int heat) {
		create(world, pos.getX(), pos.getY(), pos.getZ(), face, sourceBlock, sourceMeta, erosion, heat);
	}

	public void create(World world, int x, int y, int z, ForgeDirection face, Block sourceBlock, int sourceMeta, Erosion erosion, int heat) {
		int meta = (face == null || face == ForgeDirection.UNKNOWN) ? 1 : face.ordinal();
		world.setBlock(x, y, z, this, meta, 3);
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof PWRMeshedWreckEntity) {
			PWRMeshedWreckEntity entity = (PWRMeshedWreckEntity) te;
			entity.wreckType = this;
			entity.resourceLocation = getBlockRegistryName(sourceBlock);
			entity.meta = sourceMeta;
			entity.erosion = erosion != null ? erosion : Erosion.NORMAL;
			entity.scorch = Math.max(0, Math.min(7, heat));
			Variation[] vars = this.getVariations().list(entity.erosion);
			entity.variation = vars.length > 0 ? world.rand.nextInt(vars.length) : 0;
			entity.markDirty();
		}
	}

	public enum Erosion {
		NONE,
		SLIGHT,
		NORMAL,
		RUBBLE;

		public int getBits() {
			return this.ordinal() << 3;
		}
	}

	public static class VariationGroupConstructor {
		Erosion writeMode = null;
		Map<Erosion, List<Variation>> map = new HashMap<Erosion, List<Variation>>();

		public VariationGroupConstructor() {
			for (Erosion value : Erosion.values()) {
				map.put(value, new ArrayList<Variation>());
			}
		}

		public VariationGroupConstructor setErosion(Erosion erosion) {
			writeMode = erosion;
			return this;
		}

		public VariationGroupConstructor addVariation(String meshName, WreckBound... hitboxes) {
			if (writeMode == null) {
				throw new LeafiaDevFlaw("setErosion must be called before using addVariation!");
			}
			List<Variation> list = map.get(writeMode);
			if (list.size() >= 8) {
				throw new LeafiaDevFlaw("Variations can only be added max 8 for each Erosion level!");
			}
			list.add(new Variation((list.size() << 5) + writeMode.getBits(), meshName, hitboxes));
			return this;
		}

		public VariationGroup compile() {
			Map<Erosion, Variation[]> arrayMap = new HashMap<Erosion, Variation[]>();
			for (Map.Entry<Erosion, List<Variation>> entry : map.entrySet()) {
				Variation[] array = new Variation[entry.getValue().size()];
				for (int i = 0; i < entry.getValue().size(); i++) {
					array[i] = entry.getValue().get(i);
				}
				arrayMap.put(entry.getKey(), array);
			}
			return new VariationGroup(
					arrayMap.get(Erosion.NONE),
					arrayMap.get(Erosion.SLIGHT),
					arrayMap.get(Erosion.NORMAL),
					arrayMap.get(Erosion.RUBBLE)
			);
		}
	}

	public static class VariationGroup {
		public final Variation[] NONE;
		public final Variation[] SLIGHT;
		public final Variation[] NORMAL;
		public final Variation[] RUBBLE;

		private VariationGroup(Variation[] NONE, Variation[] SLIGHT, Variation[] NORMAL, Variation[] RUBBLE) {
			if (NONE == null) NONE = new Variation[0];
			if (SLIGHT == null) SLIGHT = new Variation[0];
			if (NORMAL == null) NORMAL = new Variation[0];
			if (RUBBLE == null) RUBBLE = new Variation[0];
			this.NONE = NONE;
			this.SLIGHT = SLIGHT;
			this.NORMAL = NORMAL;
			this.RUBBLE = RUBBLE;
		}

		public Variation[] list(Erosion erosion) {
			switch (erosion) {
				case NONE:
					return NONE;
				case SLIGHT:
					return SLIGHT;
				case NORMAL:
					return NORMAL;
				case RUBBLE:
					return RUBBLE;
				default:
					throw new LeafiaDevFlaw("Unexpected item for Erosion enum");
			}
		}

		public Variation fromBits(int bits) {
			Variation[] vars = list(Erosion.values()[(bits >> 3) & 0b11]);
			int idx = (bits >> 5) & 0b111;
			if (vars.length == 0) {
				return null;
			}
			return vars[Math.min(idx, vars.length - 1)];
		}

		public Variation get(Erosion erosion, int variation) {
			Variation[] vars = list(erosion);
			if (vars.length == 0) {
				return null;
			}
			int idx = Math.max(0, Math.min(variation, vars.length - 1));
			return vars[idx];
		}
	}

	public enum RuntimeRenderType {
		PARTICLE,
		ALL_SIX,
		SIDE_TOP,
		SIDE_TOP_BOTTOM
	}

	public static class Variation {
		public final String meshName;
		public final WreckBound[] hitboxes;
		public final boolean collision;
		public final int bits;
		public RuntimeRenderType renderType = null;

		Variation(int bits, String meshName, WreckBound[] hitboxes) {
			this.bits = bits;
			this.meshName = meshName;
			if (hitboxes == null) {
				this.collision = true;
				this.hitboxes = new WreckBound[] { new WreckBound(0, 0, 2, 2, 0, 2) };
			} else {
				this.collision = (hitboxes.length > 0);
				this.hitboxes = hitboxes;
			}
		}
	}

	public static class WreckBound {
		double front0;
		double front1;
		double up0;
		double up1;
		double right0;
		double right1;
		Vec3 lookVector = Vec3.createVectorHelper(0.0D, 0.0D, 1.0D);
		Vec3 upVector = Vec3.createVectorHelper(0.0D, 1.0D, 0.0D);
		Vec3 rightVector = Vec3.createVectorHelper(1.0D, 0.0D, 0.0D);

		private WreckBound() {
		}

		public WreckBound(double x, double f, double width, double thickness, double y, double height) {
			front0 = (f - thickness / 2.0D) / 2.0D;
			right0 = (x - width / 2.0D) / 2.0D;
			up0 = (y - 1.0D) / 2.0D;
			front1 = (f + thickness / 2.0D) / 2.0D;
			right1 = (x + width / 2.0D) / 2.0D;
			up1 = (y - 1.0D + height) / 2.0D;
		}

		public static WreckBound blend(double x0, double f0, double x1, double f1, double y, double height) {
			return new WreckBound(
					(x0 + x1) / 10.0D,
					-(f0 + f1) / 10.0D,
					Math.abs(x1 - x0) / 5.0D,
					Math.abs(f1 - f0) / 5.0D,
					y / 5.0D,
					height / 5.0D
			);
		}

		private static Vec3 vecScale(Vec3 v, double s) {
			return Vec3.createVectorHelper(v.xCoord * s, v.yCoord * s, v.zCoord * s);
		}

		private static Vec3 vecAdd(Vec3 a, Vec3 b) {
			return Vec3.createVectorHelper(a.xCoord + b.xCoord, a.yCoord + b.yCoord, a.zCoord + b.zCoord);
		}

		private static Vec3 vecSub(Vec3 a, Vec3 b) {
			return Vec3.createVectorHelper(a.xCoord - b.xCoord, a.yCoord - b.yCoord, a.zCoord - b.zCoord);
		}

		public WreckBound reflect() {
			WreckBound bound = new WreckBound();
			bound.front0 = this.front0;
			bound.front1 = this.front1;
			bound.up0 = this.up0;
			bound.up1 = this.up1;
			bound.right0 = this.right0;
			bound.right1 = this.right1;
			bound.lookVector = Vec3.createVectorHelper(this.lookVector.xCoord, this.lookVector.yCoord, this.lookVector.zCoord);
			bound.upVector = Vec3.createVectorHelper(this.upVector.xCoord, this.upVector.yCoord, this.upVector.zCoord);
			bound.rightVector = Vec3.createVectorHelper(this.rightVector.xCoord, this.rightVector.yCoord, this.rightVector.zCoord);
			return bound;
		}

		public WreckBound rotateY(double angle) {
			WreckBound bound = reflect();
			double cos = Math.cos(angle / 180.0D * Math.PI);
			double sin = Math.sin(angle / 180.0D * Math.PI);
			bound.rightVector = vecAdd(vecScale(rightVector, cos), vecScale(lookVector, sin));
			bound.lookVector = vecSub(vecScale(lookVector, cos), vecScale(rightVector, sin));
			return bound;
		}

		public WreckBound rotateZ(double angle) {
			WreckBound bound = reflect();
			double cos = Math.cos(angle / 180.0D * Math.PI);
			double sin = Math.sin(angle / 180.0D * Math.PI);
			bound.rightVector = vecAdd(vecScale(rightVector, cos), vecScale(upVector, sin));
			bound.upVector = vecSub(vecScale(upVector, cos), vecScale(rightVector, sin));
			return bound;
		}

		public WreckBound rotateX(double angle) {
			WreckBound bound = reflect();
			double cos = Math.cos(angle / 180.0D * Math.PI);
			double sin = Math.sin(angle / 180.0D * Math.PI);
			bound.lookVector = vecAdd(vecScale(lookVector, cos), vecScale(upVector, sin));
			bound.upVector = vecSub(vecScale(upVector, cos), vecScale(lookVector, sin));
			return bound;
		}

		public AxisAlignedBB compile() {
			return compile(0, 0, 0);
		}

		public AxisAlignedBB compile(int offsetX, int offsetY, int offsetZ) {
			Vec3 base = Vec3.createVectorHelper(0.5D + offsetX, 0.5D + offsetY, 0.5D + offsetZ);
			Vec3 vec0 = vecAdd(vecAdd(vecAdd(base, vecScale(rightVector, right0)), vecScale(upVector, up0)), vecScale(lookVector, -front1));
			Vec3 vec1 = vecAdd(vecAdd(vecAdd(base, vecScale(rightVector, right1)), vecScale(upVector, up1)), vecScale(lookVector, -front0));
			return AxisAlignedBB.getBoundingBox(
					Math.min(vec0.xCoord, vec1.xCoord), Math.min(vec0.yCoord, vec1.yCoord), Math.min(vec0.zCoord, vec1.zCoord),
					Math.max(vec0.xCoord, vec1.xCoord), Math.max(vec0.yCoord, vec1.yCoord), Math.max(vec0.zCoord, vec1.zCoord)
			);
		}
	}
}
