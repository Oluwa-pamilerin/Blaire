/*---------------------------------------------------------------------------------------------
 *  Copyright (c) Microsoft Corporation. All rights reserved.
 *  Licensed under the MIT License. See License.txt in the project root for license information.
 *--------------------------------------------------------------------------------------------*/

import { AbstractExtHostConsoleForwarder } from '../common/extHostConsoleForwarder.js';
import { IExtHostInitDataService } from '../common/extHostInitDataService.js';
import { IExtHostRpcService } from '../common/extHostRpcService.js';
import { NativeLogMarkers } from '../../services/extensions/common/extensionHostProtocol.js';

const MAX_STREAM_BUFFER_LENGTH = 1024 * 1024;

export class ExtHostConsoleForwarder extends AbstractExtHostConsoleForwarder {

	private _isMakingConsoleCall = false;

	constructor(
		@IExtHostRpcService extHostRpc: IExtHostRpcService,
		@IExtHostInitDataService initData: IExtHostInitDataService,
	) {
		super(extHostRpc, initData);

		this._wrapStream('stderr', 'error');
		this._wrapStream('stdout', 'log');
	}

	protected override _nativeConsoleLogMessage(
		method: 'log' | 'info' | 'warn' | 'error' | 'debug',
		original: (...args: any[]) => void,
		args: IArguments
	): void {
		const stream = method === 'error' || method === 'warn' ? process.stderr : process.stdout;
		this._isMakingConsoleCall = true;

		try {
			stream.write(`\n${NativeLogMarkers.Start}\n`);
			const safeArgs = Array.from(args); // ✅ Convert IArguments to array
			original.apply(console, safeArgs);
			stream.write(`\n${NativeLogMarkers.End}\n`);
		} catch (error) {
			stream.write(`\n[ConsoleForwarderError] ${(error as Error).message}\n`);
		} finally {
			this._isMakingConsoleCall = false;
		}
	}

	/**
	 * Wraps process.stderr/stdout.write() so that it is transmitted to the
	 * renderer or CLI. It both calls through to the original method as well
	 * as to console.log with complete lines so that they're made available
	 * to the debugger/CLI.
	 */
	private _wrapStream(
		streamName: 'stdout' | 'stderr',
		severity: 'log' | 'warn' | 'error'
	): void {
		const stream = process[streamName];
		const original = stream.write.bind(stream);

		let buf = '';

		Object.defineProperty(stream, 'write', {
			set: () => { /* no-op */ },
			get: () => (
				chunk: Uint8Array | string,
				encoding?: BufferEncoding,
				callback?: (err?: Error | null | undefined) => void // ✅ Correct Node stream type
			): boolean => {
				try {
					if (!this._isMakingConsoleCall) {
						let chunkStr: string;

						if (typeof chunk === 'string') {
							chunkStr = chunk;
						} else if (Buffer.isBuffer(chunk)) {
							chunkStr = chunk.toString(encoding);
						} else {
							chunkStr = new TextDecoder().decode(chunk);
						}

						buf += chunkStr;

						const eol = buf.length > MAX_STREAM_BUFFER_LENGTH ? buf.length : buf.lastIndexOf('\n');
						if (eol !== -1) {
							console[severity](buf.slice(0, eol));
							buf = buf.slice(eol + 1);
						}
					}

					return original(chunk, encoding, callback);
				} catch (err) {
					console.error('[StreamWrapperError]', (err as Error).message);
					return false;
				}
			},
		});
	}
}
