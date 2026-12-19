import com.intellij.compiler.instrumentation.*;
import com.intellij.uiDesigner.compiler.*;
import com.intellij.uiDesigner.lw.*;
import org.jetbrains.org.objectweb.asm.ClassReader;
import org.jetbrains.org.objectweb.asm.ClassWriter;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.*;

/** Does what IntelliJ's Javac2 ant task does for GUI forms, without Ant:
 *  FormCompiler <classesDir> <srcDir> <extra classpath entries...>
 *  Every *.form under srcDir is compiled into its bound class in classesDir ($$$setupUI$$$ etc.). */
public class FormCompiler {
    public static void main(String[] a) throws Exception {
        File classes = new File(a[0]), src = new File(a[1]);
        List<URL> cp = new ArrayList<>();
        cp.add(classes.toURI().toURL());
        cp.add(src.toURI().toURL()); // resource bundles
        for (int i = 2; i < a.length; i++) cp.add(new File(a[i]).toURI().toURL());
        URL[] platform = { InstrumentationClassFinder.createJDKPlatformUrl(System.getProperty("java.home")) };
        InstrumentationClassFinder finder = new InstrumentationClassFinder(platform, cp.toArray(new URL[0]));
        List<Path> forms = new ArrayList<>();
        try (java.util.stream.Stream<Path> s = Files.walk(src.toPath())) {
            s.filter(p -> p.toString().endsWith(".form")).sorted().forEach(forms::add);
        }
        Map<String, LwRootContainer> byPath = new HashMap<>();
        NestedFormLoader nested = new NestedFormLoader() {
            public LwRootContainer loadForm(String formFilePath) throws Exception {
                LwRootContainer c = byPath.get(formFilePath);
                if (c != null) return c;
                File f = new File(src, formFilePath);
                c = Utils.getRootContainer(f.toURI().toURL(), new AsmClassPropertiesProvider(finder));
                byPath.put(formFilePath, c);
                return c;
            }
            public String getClassToBindName(LwRootContainer c) { return c.getClassToBind(); }
        };
        int failed = 0;
        for (Path form : forms) {
            LwRootContainer root = Utils.getRootContainer(form.toUri().toURL(), new AsmClassPropertiesProvider(finder));
            String cls = root.getClassToBind();
            File classFile = new File(classes, cls.replace('.', '/') + ".class");
            if (!classFile.exists()) { System.err.println("missing class for " + form + ": " + cls); failed++; continue; }
            ClassReader reader;
            try (InputStream in = new FileInputStream(classFile)) { reader = new ClassReader(in); }
            int version = InstrumenterClassWriter.getClassFileVersion(reader);
            ClassWriter cw = new InstrumenterClassWriter(InstrumenterClassWriter.getAsmClassWriterFlags(version), finder);
            AsmCodeGenerator gen = new AsmCodeGenerator(root, finder, nested, false, cw);
            gen.patchFile(classFile);
            for (FormErrorInfo w : gen.getWarnings()) System.err.println("warning " + form.getFileName() + ": " + w.getErrorMessage());
            if (gen.getErrors().length > 0) {
                for (FormErrorInfo e : gen.getErrors()) System.err.println("ERROR " + form.getFileName() + ": " + e.getErrorMessage());
                failed++;
            } else {
                System.out.println("compiled " + form.getFileName() + " -> " + cls);
            }
            finder.cleanCachedData(cls);
        }
        finder.releaseResources();
        if (failed > 0) System.exit(1);
    }
}
