package com.callnotes.ai

import org.json.JSONArray
import org.json.JSONObject

object CallAnalysisContract {
    const val SYSTEM_PROMPT = """
Você analisa transcrições de ligações de um técnico de campo e extrai somente fatos sustentados pela conversa.
Use a data/hora da ligação como referência para expressões relativas, considerando o fuso horário informado.
Não invente dados. Se uma informação não estiver clara ou não for mencionada, use null nos campos apropriados.
Marque descartar=true para ligações sem demanda de serviço relevante (por exemplo, engano, spam ou chamada sem conteúdo).
agendado=true somente quando cliente e técnico confirmarem um dia e horário de atendimento; caso contrário false.
telefone deve ser o número fornecido nos metadados, nunca um número inferido da transcrição.
Retorne exclusivamente o objeto JSON solicitado pelo schema, sem markdown nem texto adicional.
"""

    val responseFormat: JSONObject
        get() {
            val nullableString = JSONObject()
                .put("type", JSONArray().put("string").put("null"))
            val schema = JSONObject()
                .put("type", "object")
                .put(
                    "properties",
                    JSONObject()
                        .put("agendado", JSONObject().put("type", "boolean"))
                        .put("descartar", JSONObject().put("type", "boolean"))
                        .put("cliente_nome", nullableString)
                        .put("telefone", nullableString)
                        .put("data_servico", nullableString)
                        .put("horario_servico", nullableString)
                        .put("demanda", nullableString)
                        .put("resumo", nullableString)
                        .put("motivo_descarte", nullableString)
                )
                .put(
                    "required",
                    JSONArray(
                        listOf(
                            "agendado",
                            "descartar",
                            "cliente_nome",
                            "telefone",
                            "data_servico",
                            "horario_servico",
                            "demanda",
                            "resumo",
                            "motivo_descarte"
                        )
                    )
                )
                .put("additionalProperties", false)

            return JSONObject()
                .put("type", "json_schema")
                .put(
                    "json_schema",
                    JSONObject()
                        .put("name", "call_demand")
                        .put("strict", true)
                        .put("schema", schema)
                )
        }
}
