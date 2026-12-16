package ortus.boxlang.modules.tika.bifs;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.tika.Tika;

import ortus.boxlang.runtime.bifs.BoxBIF;
import ortus.boxlang.runtime.context.IBoxContext;
import ortus.boxlang.runtime.dynamic.casters.BoxFileCaster;
import ortus.boxlang.runtime.scopes.ArgumentsScope;
import ortus.boxlang.runtime.scopes.Key;
import ortus.boxlang.runtime.types.exceptions.BoxIOException;

@BoxBIF
public class FileGetMimeType extends ortus.boxlang.runtime.bifs.global.io.FileGetMimeType {

	private static final Tika tika = new Tika();

	@Override
	public Object _invoke( IBoxContext context, ArgumentsScope arguments ) {
		if ( !arguments.getAsBoolean( Key.strict ) ) {
			return super._invoke( context, arguments );
		}

		super._invoke( context, arguments );
		Path path = Path.of( BoxFileCaster.cast( context, arguments.get( Key.file ) ).filepath );
		try ( InputStream stream = Files.newInputStream( path ) ) {
			return tika.detect( stream );
		} catch ( IOException e ) {
			throw new BoxIOException( e );
		}
	}
}
