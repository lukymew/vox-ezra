// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

//! Conversões entre os tipos do motor e os da ponte. Só copiam campos.

use crate::{Draft, MarkdownMeta, RenderedNote, VoxError};

impl From<Draft> for vox_capture::Draft {
    fn from(d: Draft) -> Self {
        Self {
            title: d.title,
            body: d.body,
            tags: d.tags,
        }
    }
}

impl From<vox_capture::Draft> for Draft {
    fn from(d: vox_capture::Draft) -> Self {
        Self {
            title: d.title,
            body: d.body,
            tags: d.tags,
        }
    }
}

impl From<vox_capture::RenderedNote> for RenderedNote {
    fn from(n: vox_capture::RenderedNote) -> Self {
        Self {
            path: n.path,
            content: n.content,
        }
    }
}

impl From<vox_capture::MarkdownMeta> for MarkdownMeta {
    fn from(m: vox_capture::MarkdownMeta) -> Self {
        Self {
            title: m.title,
            tags: m.tags,
            links: m.links,
        }
    }
}

impl From<vox_shared::VoxError> for VoxError {
    fn from(e: vox_shared::VoxError) -> Self {
        use vox_shared::VoxError as Core;
        match e {
            Core::NotFound(detail) => Self::NotFound { detail },
            Core::Io(detail) => Self::Io { detail },
            Core::InvalidInput(detail) => Self::InvalidInput { detail },
            Core::Unsupported(detail) => Self::Unsupported { detail },
        }
    }
}

impl From<VoxError> for vox_shared::VoxError {
    fn from(e: VoxError) -> Self {
        match e {
            VoxError::NotFound { detail } => Self::NotFound(detail),
            VoxError::Io { detail } => Self::Io(detail),
            VoxError::InvalidInput { detail } => Self::InvalidInput(detail),
            VoxError::Unsupported { detail } => Self::Unsupported(detail),
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn draft() -> Draft {
        Draft {
            title: "Ideia".to_string(),
            body: "Texto".to_string(),
            tags: vec!["voz".to_string(), "mvp".to_string()],
        }
    }

    #[test]
    fn rascunho_ida_e_volta_nao_perde_campos() {
        let core: vox_capture::Draft = draft().into();
        assert_eq!(core.title, "Ideia");
        assert_eq!(core.body, "Texto");
        assert_eq!(core.tags, vec!["voz", "mvp"]);
        assert_eq!(Draft::from(core), draft());
    }

    #[test]
    fn nota_renderizada_copia_os_campos() {
        let core = vox_capture::RenderedNote {
            path: "_inbox/A.md".to_string(),
            content: "texto".to_string(),
        };
        let ffi = RenderedNote::from(core);
        assert_eq!(
            (ffi.path.as_str(), ffi.content.as_str()),
            ("_inbox/A.md", "texto")
        );
    }

    #[test]
    fn meta_copia_os_campos_inclusive_o_titulo_ausente() {
        let core = vox_capture::MarkdownMeta {
            title: None,
            tags: vec!["a".to_string()],
            links: vec!["B".to_string()],
        };
        let ffi = MarkdownMeta::from(core);
        assert_eq!(ffi.title, None);
        assert_eq!(ffi.tags, vec!["a"]);
        assert_eq!(ffi.links, vec!["B"]);
    }

    #[test]
    fn cada_variante_de_erro_faz_ida_e_volta() {
        use vox_shared::VoxError as Core;
        let todos = [
            Core::NotFound("a".to_string()),
            Core::Io("b".to_string()),
            Core::InvalidInput("c".to_string()),
            Core::Unsupported("d".to_string()),
        ];
        for erro in todos {
            let ffi = VoxError::from(erro.clone());
            assert_eq!(Core::from(ffi), erro);
        }
    }

    #[test]
    fn erro_mantem_a_mensagem_em_portugues() {
        let ffi = VoxError::from(vox_shared::VoxError::NotFound("_inbox/A.md".to_string()));
        assert_eq!(ffi.to_string(), "não encontrado: _inbox/A.md");
    }
}
