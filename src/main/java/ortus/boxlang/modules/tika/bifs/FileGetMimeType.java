package ortus.boxlang.modules.tika.bifs;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.tika.Tika;

import ortus.boxlang.runtime.bifs.BoxBIF;
import ortus.boxlang.runtime.context.IBoxContext;
import ortus.boxlang.runtime.dynamic.casters.BoxFileCaster;
import ortus.boxlang.runtime.scopes.ArgumentsScope;
import ortus.boxlang.runtime.scopes.Key;
import ortus.boxlang.runtime.types.exceptions.BoxRuntimeException;

@BoxBIF
public class FileGetMimeType extends ortus.boxlang.runtime.bifs.global.io.FileGetMimeType {

	private static final Tika tika = new Tika();

	/**
	 * Gets the MIME type of a file, using the file name and contents. If no type can be determined, `application/octet-stream` is returned.
	 *
	 * @argument.file The file path or file object to get the MIME type for. This may also be a URL
	 *
	 * @argument.strict Optional. Defaults to true. When true, an exception is thrown if the file does not exist, is empty. When
	 *                  false, the MIME type is determined from the name alone, even for files which do not exist.
	 *
	 * @param context   The context in which the BIF is being invoked.
	 * @param arguments Argument scope for the BIF.
	 *
	 * @return The MIME type as a string, for example `text/plain`.
	 */
	@Override
	public Object _invoke( IBoxContext context, ArgumentsScope arguments ) {
		if ( !arguments.getAsBoolean( Key.strict ) ) {
			return super._invoke( context, arguments );
		}

		Object	fileArgument	= arguments.get( Key.file );
		URL		url				= toURL( fileArgument );
		if ( url != null ) {
			try {
				return tika.detect( url );
			} catch ( IOException e ) {
				throw new BoxRuntimeException(
				    "An exception occurred attempting to detect the MIME type for the URL ["
				        + arguments.getAsString( Key.file )
				        + "]",
				    e
				);
			}
		}

		Path path = Path.of( BoxFileCaster.cast( context, fileArgument ).filepath );
		try ( InputStream stream = Files.newInputStream( path ) ) {
			return tika.detect( stream );

		} catch ( IOException e ) {
			throw new BoxRuntimeException(
			    "The file ["
			        + arguments.getAsString( Key.file )
			        + "] does not exist. The MIME type could not be determined."

			);
		}

	}

	private URL toURL( Object fileArgument ) {
		if ( ! ( fileArgument instanceof String value ) || !value.regionMatches( true, 0, "http", 0, 4 ) ) {

			return null;
		}

		try {
			return new URI( value ).toURL();
		} catch ( Exception e ) {
			return null;
		}
	}
}
