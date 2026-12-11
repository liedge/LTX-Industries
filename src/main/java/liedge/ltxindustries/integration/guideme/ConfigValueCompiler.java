package liedge.ltxindustries.integration.guideme;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.flow.LytFlowParent;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import liedge.limacore.util.LimaTextUtil;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

final class ConfigValueCompiler extends FlowTagCompiler
{
    private final String tag;
    private final Supplier<ModConfigSpec> specGetter;

    ConfigValueCompiler(String tag, Supplier<ModConfigSpec> specGetter)
    {
        this.tag = tag;
        this.specGetter = specGetter;
    }

    @Override
    protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el)
    {
        ModConfigSpec spec = specGetter.get();
        if (!spec.isLoaded())
        {
            parent.appendError(compiler, "Server config not loaded yet", el);
            return;
        }
        UnmodifiableConfig cfg = spec.getValues();

        String key = MdxAttrs.getString(compiler, parent, el, "key", "");
        Number value = getConfigValue(compiler, parent, el, cfg, key);
        if (value == null) return;

        Format format = MdxAttrs.getEnum(compiler, parent, el, "format", Format.NONE);
        if (format == null) return;

        parent.appendText(format.formatter.apply(value));
    }

    @Override
    public Set<String> getTagNames()
    {
        return Set.of(tag);
    }

    private @Nullable Number getConfigValue(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el, UnmodifiableConfig values, String key)
    {
        ModConfigSpec.ConfigValue<?> raw = values.get(key);

        if (raw == null)
        {
            parent.appendError(compiler, "Invalid config key: '" + key + "'", el);
            return null;
        }
        else if (raw.get() instanceof Number n)
        {
            return n;
        }
        else
        {
            parent.appendError(compiler, "Config spec '" + key + "' is not a number", el);
            return null;
        }
    }

    private enum Format implements StringRepresentable
    {
        NONE("none", Number::toString),
        WHOLE("whole", o -> LimaTextUtil.formatWholeNumber(o.longValue())),
        PERCENTAGE("percentage", o -> LimaTextUtil.formatPercentage(o.doubleValue()));

        private final String name;
        private final Function<Number, String> formatter;

        Format(String name, Function<Number, String> formatter)
        {
            this.name = name;
            this.formatter = formatter;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }
}